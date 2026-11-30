package guesthouse.oauth2.service;

import guesthouse.oauth2.exception.AuthErrorCode;
import guesthouse.oauth2.exception.AuthenticationException;
import io.jsonwebtoken.Jwts;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.nio.file.Files;
import java.nio.file.Path;
import java.security.KeyFactory;
import java.security.PrivateKey;
import java.security.spec.PKCS8EncodedKeySpec;
import java.time.Instant;
import java.util.Base64;
import java.util.Date;

/**
 * Apple .p8 키로 수명이 짧은 ES256 client secret을 만든다. 키는 설정 문자열 또는 파일에서 읽으며 로그인 응답에 노출하지 않는다.
 */
@Component
public class AppleClientSecretProvider {

    private final String teamId;
    private final String keyId;
    private final String clientId;
    private final String privateKeyPem;
    private final String privateKeyPath;

    public AppleClientSecretProvider(
            @Value("${oauth2.apple.team-id:}") String teamId,
            @Value("${oauth2.apple.key-id:}") String keyId,
            @Value("${oauth2.apple.client-id:}") String clientId,
            @Value("${oauth2.apple.private-key:}") String privateKeyPem,
            @Value("${oauth2.apple.private-key-path:}") String privateKeyPath
    ) {
        this.teamId = teamId;
        this.keyId = keyId;
        this.clientId = clientId;
        this.privateKeyPem = privateKeyPem;
        this.privateKeyPath = privateKeyPath;
    }

    public String create() {
        validateConfiguration();
        Instant now = Instant.now();

        return Jwts.builder()
                .header().keyId(keyId).and()
                .issuer(teamId)
                .subject(clientId)
                .audience().add("https://appleid.apple.com").and()
                .issuedAt(Date.from(now))
                .expiration(Date.from(now.plusSeconds(300)))
                .signWith(parsePrivateKey(), Jwts.SIG.ES256)
                .compact();
    }

    private void validateConfiguration() {
        if (teamId.isBlank() || keyId.isBlank() || clientId.isBlank()
                || (privateKeyPem.isBlank() && privateKeyPath.isBlank())) {
            throw new AuthenticationException(AuthErrorCode.APPLE_CONFIGURATION_MISSING);
        }
    }

    private PrivateKey parsePrivateKey() {
        try {
            String keyMaterial = privateKeyPem.isBlank()
                    ? Files.readString(Path.of(privateKeyPath))
                    : privateKeyPem;
            String normalized = keyMaterial
                    .replace("\\n", "\n")
                    .replace("-----BEGIN PRIVATE KEY-----", "")
                    .replace("-----END PRIVATE KEY-----", "")
                    .replaceAll("\\s", "");
            byte[] keyBytes = Base64.getDecoder().decode(normalized);
            return KeyFactory.getInstance("EC").generatePrivate(new PKCS8EncodedKeySpec(keyBytes));
        } catch (Exception e) {
            throw new AuthenticationException(AuthErrorCode.APPLE_CONFIGURATION_MISSING, e);
        }
    }
}
