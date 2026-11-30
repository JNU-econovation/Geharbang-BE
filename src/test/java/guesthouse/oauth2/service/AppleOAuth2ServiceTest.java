package guesthouse.oauth2.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import guesthouse.oauth2.exception.AuthenticationException;
import org.junit.jupiter.api.Test;
import org.springframework.web.reactive.function.client.WebClient;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

class AppleOAuth2ServiceTest {

    private final AppleOAuth2Service service = new AppleOAuth2Service(
            new ObjectMapper(),
            new AppleClientSecretProvider("", "", "com.econovation.geharbang", "", ""),
            WebClient.builder()
    );

    @Test
    void rejectsBlankIdentityTokenBeforeCallingApple() {
        assertThatThrownBy(() -> service.verifyAndGetSubject("", "nonce"))
                .isInstanceOf(AuthenticationException.class);
    }

    @Test
    void rejectsBlankNonceBeforeCallingApple() {
        assertThatThrownBy(() -> service.verifyAndGetSubject("token", ""))
                .isInstanceOf(AuthenticationException.class);
    }

    @Test
    void rejectsBlankAuthorizationCodeBeforeCallingApple() {
        assertThatThrownBy(() -> service.exchangeAuthorizationCode(""))
                .isInstanceOf(AuthenticationException.class);
    }
}
