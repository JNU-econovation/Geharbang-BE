package guesthouse.user.service;

import guesthouse.oauth2.domain.vo.Provider;
import guesthouse.oauth2.repository.Oauth2AccountRepository;
import guesthouse.oauth2.service.AppleOAuth2Service;
import guesthouse.oauth2.service.AppleTokenCipher;
import guesthouse.oauth2.exception.AuthenticationException;
import guesthouse.oauth2.exception.AuthErrorCode;
import guesthouse.user.repository.UserRepository;
import guesthouse.guestHousePost.service.GuestHousePostService;
import guesthouse.staffrecruitment.service.StaffRecruitmentService;
import guesthouse.review.service.ReviewService;
import jakarta.persistence.EntityManager;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Apple 연결을 먼저 해제하고 회원의 게시글·지원서·대화·인증 정보를 삭제한다. 파일 삭제 작업도 함께 저장하되 실제 파일은 DB 커밋 뒤에 정리한다.
 */
@Service
@RequiredArgsConstructor
public class AccountWithdrawalService {
    private final Oauth2AccountRepository accounts;
    private final UserRepository users;
    private final AppleOAuth2Service apple;
    private final AppleTokenCipher cipher;
    private final EntityManager em;
    private final GuestHousePostService guestHouses;
    private final StaffRecruitmentService recruitments;
    private final ReviewService reviews;
    private final WithdrawalFileCleanup fileCleanup;

    @Transactional
    public void withdraw(Long userId) {
        var user = users.findById(userId).orElseThrow(() ->
                new guesthouse.user.exception.UserException(guesthouse.user.exception.UserErrorCode.NOT_FOUND));
        var linkedAccounts = accounts.findByUserId(userId);
        for (var account : linkedAccounts) {
            if (account.getProvider() == Provider.APPLE) {
                if (account.getAppleRefreshToken() == null) {
                    throw new AuthenticationException(AuthErrorCode.APPLE_REAUTHENTICATION_REQUIRED);
                }
                apple.revoke(cipher.decrypt(account.getAppleRefreshToken()));
            }
        }
        fileCleanup.enqueue(userId);
        ids("select r.id from Review r where r.userId = :uid", userId)
                .forEach(id -> reviews.delete(id, userId));
        ids("select s.id from StaffRecruitment s where s.ownerId = :uid", userId)
                .forEach(id -> recruitments.deleteStaffRecruitment(userId, id));
        ids("select g.id from GuestHousePost g where g.ownerId = :uid", userId)
                .forEach(id -> guestHouses.deleteGuestHousePost(userId, id));
        remove("ChatMessage", "e.chatRoomId in (select r.id from ChatRoom r where r.ownerId = :uid or r.applicantId = :uid)", userId);
        remove("ChatRoom", "e.ownerId = :uid or e.applicantId = :uid", userId);
        remove("AiConversationMessage", "e.conversationId in (select c.id from AiConversation c where c.userId = :uid)", userId);
        remove("AiConversation", "e.userId = :uid", userId);
        remove("ApplicationRecord", "e.userId = :uid", userId);
        remove("Application", "e.user.id = :uid", userId);
        remove("Certificate", "e.userId = :uid", userId);
        remove("Wish", "e.userId = :uid", userId);
        remove("PushToken", "e.userId = :uid", userId);
        remove("Notification", "e.receiverId = :uid", userId);
        remove("NotificationSetting", "e.userId = :uid", userId);
        accounts.deleteAll(linkedAccounts);
        users.delete(user);
        em.flush();
    }

    private java.util.List<Long> ids(String query, Long userId) {
        return em.createQuery(query, Long.class).setParameter("uid", userId).getResultList();
    }

    private void remove(String entity, String predicate, Long userId) {
        // Entity removal also cleans up element collections such as application styles.
        em.createQuery("select e from " + entity + " e where " + predicate)
                .setParameter("uid", userId).getResultList().forEach(em::remove);
        em.flush();
    }
}
