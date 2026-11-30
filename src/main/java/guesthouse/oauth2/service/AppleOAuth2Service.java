package guesthouse.oauth2.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import guesthouse.oauth2.exception.AuthErrorCode;
import guesthouse.oauth2.exception.AuthenticationException;
import guesthouse.oauth2.service.dto.AppleTokenResponse;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jws;
import io.jsonwebtoken.Jwts;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.reactive.function.client.WebClient;

import java.math.BigInteger;
import java.nio.charset.StandardCharsets;
import java.security.KeyFactory;
import java.security.MessageDigest;
import java.security.PublicKey;
import java.security.spec.RSAPublicKeySpec;
import java.time.Instant;
import java.util.Base64;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Apple ID token의 서명·발급자·대상 앱·nonce를 검증한다. 인증 코드를 교환하거나 탈퇴 시 refresh token을 철회할 때 Apple API를 호출한다.
 */
@Service
@RequiredArgsConstructor
public class AppleOAuth2Service {

    private static final String APPLE_ISSUER = "https://appleid.apple.com";
    private static final String APPLE_KEYS_URL = "https://appleid.apple.com/auth/keys";
    private static final String APPLE_TOKEN_URL = "https://appleid.apple.com/auth/token";
    private static final long KEY_CACHE_SECONDS = 3600;

    private final ObjectMapper objectMapper;
    private final AppleClientSecretProvider clientSecretProvider;
    private final WebClient.Builder webClientBuilder;
    private final Map<String, CachedKey> keyCache = new ConcurrentHashMap<>();

    @Value("${oauth2.apple.client-id:}")
    private String clientId;

    public void revoke(String refreshToken) {
        MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
        form.add("client_id", clientId);
        form.add("client_secret", clientSecretProvider.create());
        form.add("token", refreshToken);
        form.add("token_type_hint", "refresh_token");
        try {
            webClientBuilder.build().post().uri("https://appleid.apple.com/auth/revoke")
                    .contentType(MediaType.APPLICATION_FORM_URLENCODED).bodyValue(form)
                    .retrieve().toBodilessEntity().block(java.time.Duration.ofSeconds(15));
        } catch (Exception e) {
            throw new AuthenticationException(AuthErrorCode.APPLE_TOKEN_REVOCATION_FAILED);
        }
    }

    public String verifyAndGetSubject(String identityToken, String rawNonce) {
        if (identityToken == null || identityToken.isBlank() || rawNonce == null || rawNonce.isBlank()) {
            throw new AuthenticationException(AuthErrorCode.APPLE_LOGIN_INVALID_REQUEST);
        }

        try {
            Map<String, Object> header = decodeJsonPart(identityToken, 0);
            String keyId = (String) header.get("kid");
            String algorithm = (String) header.get("alg");
            if (keyId == null || !"RS256".equals(algorithm)) {
                throw new AuthenticationException(AuthErrorCode.APPLE_TOKEN_INVALID);
            }

            Jws<Claims> verified = Jwts.parser()
                    .verifyWith(getPublicKey(keyId))
                    .requireIssuer(APPLE_ISSUER)
                    .build()
                    .parseSignedClaims(identityToken);

            Claims claims = verified.getPayload();
            if (!claims.getAudience().contains(clientId)) {
                throw new AuthenticationException(AuthErrorCode.APPLE_TOKEN_INVALID);
            }
            String expectedNonce = sha256(rawNonce);
            Object tokenNonce = claims.get("nonce");
            if (tokenNonce == null || !MessageDigest.isEqual(
                    expectedNonce.getBytes(StandardCharsets.UTF_8),
                    tokenNonce.toString().getBytes(StandardCharsets.UTF_8)
            )) {
                throw new AuthenticationException(AuthErrorCode.APPLE_NONCE_MISMATCH);
            }

            String subject = claims.getSubject();
            if (subject == null || subject.isBlank()) {
                throw new AuthenticationException(AuthErrorCode.APPLE_TOKEN_INVALID);
            }
            return subject;
        } catch (AuthenticationException e) {
            throw e;
        } catch (Exception e) {
            throw new AuthenticationException(AuthErrorCode.APPLE_TOKEN_INVALID, e);
        }
    }

    public String verifyAndGetSubject(String identityToken) {
        if (identityToken == null || identityToken.isBlank()) {
            throw new AuthenticationException(AuthErrorCode.APPLE_TOKEN_INVALID);
        }

        try {
            Map<String, Object> header = decodeJsonPart(identityToken, 0);
            String keyId = (String) header.get("kid");
            String algorithm = (String) header.get("alg");
            if (keyId == null || !"RS256".equals(algorithm)) {
                throw new AuthenticationException(AuthErrorCode.APPLE_TOKEN_INVALID);
            }
            Claims claims = Jwts.parser()
                    .verifyWith(getPublicKey(keyId))
                    .requireIssuer(APPLE_ISSUER)
                    .build()
                    .parseSignedClaims(identityToken)
                    .getPayload();
            if (!claims.getAudience().contains(clientId)
                    || claims.getSubject() == null
                    || claims.getSubject().isBlank()) {
                throw new AuthenticationException(AuthErrorCode.APPLE_TOKEN_INVALID);
            }
            return claims.getSubject();
        } catch (AuthenticationException e) {
            throw e;
        } catch (Exception e) {
            throw new AuthenticationException(AuthErrorCode.APPLE_TOKEN_INVALID, e);
        }
    }

    public AppleTokenResponse exchangeAuthorizationCode(String authorizationCode) {
        if (authorizationCode == null || authorizationCode.isBlank()) {
            throw new AuthenticationException(AuthErrorCode.APPLE_LOGIN_INVALID_REQUEST);
        }

        MultiValueMap<String, String> formData = new LinkedMultiValueMap<>();
        formData.add("grant_type", "authorization_code");
        formData.add("client_id", clientId);
        formData.add("client_secret", clientSecretProvider.create());
        formData.add("code", authorizationCode);

        try {
            AppleTokenResponse response = webClientBuilder.build()
                    .post()
                    .uri(APPLE_TOKEN_URL)
                    .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                    .bodyValue(formData)
                    .retrieve()
                    .bodyToMono(AppleTokenResponse.class)
                    .block();
            if (response == null || response.idToken() == null) {
                throw new AuthenticationException(AuthErrorCode.APPLE_TOKEN_EXCHANGE_FAILED);
            }
            return response;
        } catch (AuthenticationException e) {
            throw e;
        } catch (Exception e) {
            throw new AuthenticationException(AuthErrorCode.APPLE_TOKEN_EXCHANGE_FAILED, e);
        }
    }

    private PublicKey getPublicKey(String keyId) {
        CachedKey cached = keyCache.get(keyId);
        if (cached != null && cached.expiresAt().isAfter(Instant.now())) {
            return cached.publicKey();
        }
        refreshKeys();
        CachedKey refreshed = keyCache.get(keyId);
        if (refreshed == null) {
            throw new AuthenticationException(AuthErrorCode.APPLE_TOKEN_INVALID);
        }
        return refreshed.publicKey();
    }

    private void refreshKeys() {
        try {
            Map<String, Object> response = webClientBuilder.build()
                    .get()
                    .uri(APPLE_KEYS_URL)
                    .retrieve()
                    .bodyToMono(new org.springframework.core.ParameterizedTypeReference<Map<String, Object>>() {})
                    .block();
            if (response == null || !(response.get("keys") instanceof List<?> keys)) {
                throw new AuthenticationException(AuthErrorCode.APPLE_PUBLIC_KEY_UNAVAILABLE);
            }

            Instant expiresAt = Instant.now().plusSeconds(KEY_CACHE_SECONDS);
            for (Object value : keys) {
                Map<String, Object> jwk = objectMapper.convertValue(value, new TypeReference<>() {});
                if ("RSA".equals(jwk.get("kty")) && "RS256".equals(jwk.get("alg"))) {
                    String kid = (String) jwk.get("kid");
                    keyCache.put(kid, new CachedKey(toPublicKey(jwk), expiresAt));
                }
            }
        } catch (AuthenticationException e) {
            throw e;
        } catch (Exception e) {
            throw new AuthenticationException(AuthErrorCode.APPLE_PUBLIC_KEY_UNAVAILABLE, e);
        }
    }

    private PublicKey toPublicKey(Map<String, Object> jwk) throws Exception {
        Base64.Decoder decoder = Base64.getUrlDecoder();
        BigInteger modulus = new BigInteger(1, decoder.decode((String) jwk.get("n")));
        BigInteger exponent = new BigInteger(1, decoder.decode((String) jwk.get("e")));
        return KeyFactory.getInstance("RSA").generatePublic(new RSAPublicKeySpec(modulus, exponent));
    }

    private Map<String, Object> decodeJsonPart(String jwt, int index) throws Exception {
        String[] parts = jwt.split("\\.");
        if (parts.length != 3) {
            throw new AuthenticationException(AuthErrorCode.APPLE_TOKEN_INVALID);
        }
        byte[] decoded = Base64.getUrlDecoder().decode(parts[index]);
        return objectMapper.readValue(decoded, new TypeReference<>() {});
    }

    private String sha256(String value) throws Exception {
        byte[] digest = MessageDigest.getInstance("SHA-256")
                .digest(value.getBytes(StandardCharsets.UTF_8));
        return java.util.HexFormat.of().formatHex(digest);
    }

    private record CachedKey(PublicKey publicKey, Instant expiresAt) {
    }
}
