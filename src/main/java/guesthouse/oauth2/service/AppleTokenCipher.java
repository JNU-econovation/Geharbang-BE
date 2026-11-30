package guesthouse.oauth2.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import javax.crypto.Cipher;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.security.SecureRandom;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.util.Base64;

/**
 * Apple refresh token을 AES-256-GCM으로 암호화한다. 매 암호화에 새로운 nonce를 사용하며 키가 없거나 복호화 검증에 실패하면 처리를 중단한다.
 */
@Component
public class AppleTokenCipher {
    private final String key;
    public AppleTokenCipher(@Value("${oauth2.apple.token-encryption-key:}") String key) { this.key = key; }
    public String encrypt(String token) { return transform(token, true); }
    public String decrypt(String token) { return transform(token, false); }

    private String transform(String value, boolean encrypt) {
        try {
            byte[] keyBytes = Base64.getDecoder().decode(key);
            if (keyBytes.length != 32) throw new IllegalArgumentException();
            Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
            byte[] nonce = new byte[12];
            byte[] input;
            if (encrypt) {
                new SecureRandom().nextBytes(nonce);
                input = value.getBytes(StandardCharsets.UTF_8);
            } else {
                ByteBuffer buffer = ByteBuffer.wrap(Base64.getDecoder().decode(value));
                buffer.get(nonce);
                input = new byte[buffer.remaining()];
                buffer.get(input);
            }
            cipher.init(encrypt ? Cipher.ENCRYPT_MODE : Cipher.DECRYPT_MODE,
                    new SecretKeySpec(keyBytes, "AES"), new GCMParameterSpec(128, nonce));
            byte[] result = cipher.doFinal(input);
            return encrypt ? Base64.getEncoder().encodeToString(
                    ByteBuffer.allocate(nonce.length + result.length).put(nonce).put(result).array())
                    : new String(result, StandardCharsets.UTF_8);
        } catch (Exception e) {
            throw new guesthouse.oauth2.exception.AuthenticationException(
                    guesthouse.oauth2.exception.AuthErrorCode.APPLE_CONFIGURATION_MISSING);
        }
    }
}
