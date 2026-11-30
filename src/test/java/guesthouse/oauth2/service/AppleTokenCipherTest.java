package guesthouse.oauth2.service;

import org.junit.jupiter.api.Test;
import java.util.Base64;
import static org.assertj.core.api.Assertions.*;

class AppleTokenCipherTest {
    @Test
    void encryptsWithRandomNonceAndRejectsTampering() {
        var cipher = new AppleTokenCipher(Base64.getEncoder().encodeToString(new byte[32]));
        String first = cipher.encrypt("refresh-secret");
        assertThat(first).doesNotContain("refresh-secret").isNotEqualTo(cipher.encrypt("refresh-secret"));
        assertThat(cipher.decrypt(first)).isEqualTo("refresh-secret");
        byte[] modified = Base64.getDecoder().decode(first);
        modified[modified.length - 1] ^= 1;
        assertThatThrownBy(() -> cipher.decrypt(Base64.getEncoder().encodeToString(modified)))
                .isInstanceOf(guesthouse.oauth2.exception.AuthenticationException.class);
    }

    @Test
    void missingKeyFailsClosed() {
        assertThatThrownBy(() -> new AppleTokenCipher("").encrypt("secret"))
                .isInstanceOf(guesthouse.oauth2.exception.AuthenticationException.class);
    }
}
