package guesthouse.user.service;

import guesthouse.oauth2.domain.model.Oauth2Account;
import guesthouse.oauth2.domain.vo.Provider;
import guesthouse.oauth2.repository.Oauth2AccountRepository;
import guesthouse.oauth2.service.AppleOAuth2Service;
import guesthouse.oauth2.service.AppleTokenCipher;
import guesthouse.user.domain.model.User;
import guesthouse.user.repository.UserRepository;
import guesthouse.ai.domain.AiConversation;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.transaction.annotation.Transactional;
import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@SpringBootTest
@Transactional
class AccountWithdrawalServiceTest {
    @Autowired AccountWithdrawalService service;
    @Autowired UserRepository users;
    @Autowired Oauth2AccountRepository accounts;
    @Autowired EntityManager em;
    @MockitoBean AppleOAuth2Service apple;
    @MockitoBean AppleTokenCipher cipher;

    @org.junit.jupiter.api.BeforeEach
    void createSpatialTableStubsForH2() {
        // H2 cannot create the production MySQL POINT SRID columns. These tests
        // exercise accounts without owned posts; only the ownership lookup is needed.
        em.createNativeQuery("create table if not exists staff_recruitment (id bigint primary key, owner_id bigint)").executeUpdate();
        em.createNativeQuery("create table if not exists guest_house_post (id bigint primary key, owner_id bigint)").executeUpdate();
    }

    @Test
    void deletesGoogleAccountAndPrivateConversationsWithoutCallingApple() {
        User user = users.save(new User());
        accounts.save(new Oauth2Account(user.getId(), Provider.GOOGLE, "google-test"));
        em.persist(new AiConversation(user.getId(), "withdraw-test", "private", "private", null));
        service.withdraw(user.getId());
        em.flush(); em.clear();
        assertThat(users.findById(user.getId())).isEmpty();
        assertThat(accounts.findByUserId(user.getId())).isEmpty();
        assertThat(em.createQuery("select c from AiConversation c where c.userId = :id")
                .setParameter("id", user.getId()).getResultList()).isEmpty();
        verifyNoInteractions(apple);
    }

    @Test
    void revokesAppleBeforeDeletingAccount() {
        User user = users.save(new User());
        var account = accounts.save(new Oauth2Account(user.getId(), Provider.APPLE, "apple-test"));
        account.updateAppleRefreshToken("encrypted");
        when(cipher.decrypt("encrypted")).thenReturn("refresh");
        service.withdraw(user.getId());
        verify(apple).revoke("refresh");
        assertThat(users.findById(user.getId())).isEmpty();
    }

    @Test
    void revocationFailurePreservesAccount() {
        User user = users.save(new User());
        var account = accounts.save(new Oauth2Account(user.getId(), Provider.APPLE, "apple-fail"));
        account.updateAppleRefreshToken("encrypted");
        when(cipher.decrypt("encrypted")).thenReturn("refresh");
        doThrow(new IllegalStateException("Apple unavailable")).when(apple).revoke("refresh");
        assertThatThrownBy(() -> service.withdraw(user.getId())).isInstanceOf(IllegalStateException.class);
        assertThat(users.findById(user.getId())).isPresent();
        assertThat(accounts.findByUserId(user.getId())).hasSize(1);
    }

    @Test
    void legacyAppleAccountRequiresLoginBeforeDeletion() {
        User user = users.save(new User());
        accounts.save(new Oauth2Account(user.getId(), Provider.APPLE, "apple-legacy"));
        assertThatThrownBy(() -> service.withdraw(user.getId()))
                .isInstanceOf(guesthouse.oauth2.exception.AuthenticationException.class);
        verifyNoInteractions(apple);
        assertThat(users.findById(user.getId())).isPresent();
    }
}
