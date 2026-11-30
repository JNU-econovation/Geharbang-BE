package guesthouse.oauth2.service;

import guesthouse.oauth2.exception.AuthenticationException;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import org.junit.jupiter.api.Test;

import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.interfaces.ECPrivateKey;
import java.security.interfaces.ECPublicKey;
import java.util.Base64;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class AppleClientSecretProviderTest {

    @Test
    void createsEs256ClientSecretWithAppleClaims() throws Exception {
        KeyPairGenerator generator = KeyPairGenerator.getInstance("EC");
        generator.initialize(256);
        KeyPair keyPair = generator.generateKeyPair();
        String pem = "-----BEGIN PRIVATE KEY-----\n"
                + Base64.getMimeEncoder(64, new byte[]{'\n'})
                .encodeToString(keyPair.getPrivate().getEncoded())
                + "\n-----END PRIVATE KEY-----";

        AppleClientSecretProvider provider = new AppleClientSecretProvider(
                "TEAMID1234",
                "KEYID12345",
                "com.econovation.geharbang",
                pem,
                ""
        );

        String token = provider.create();
        Claims claims = Jwts.parser()
                .verifyWith((ECPublicKey) keyPair.getPublic())
                .build()
                .parseSignedClaims(token)
                .getPayload();

        assertThat(claims.getIssuer()).isEqualTo("TEAMID1234");
        assertThat(claims.getSubject()).isEqualTo("com.econovation.geharbang");
        assertThat(claims.getAudience()).contains("https://appleid.apple.com");
        assertThat(Jwts.parser().verifyWith((ECPublicKey) keyPair.getPublic())
                .build().parseSignedClaims(token).getHeader().getKeyId())
                .isEqualTo("KEYID12345");
        assertThat(keyPair.getPrivate()).isInstanceOf(ECPrivateKey.class);
    }

    @Test
    void rejectsMissingConfiguration() {
        AppleClientSecretProvider provider = new AppleClientSecretProvider(
                "", "", "com.econovation.geharbang", "", ""
        );

        assertThatThrownBy(provider::create)
                .isInstanceOf(AuthenticationException.class);
    }
}
