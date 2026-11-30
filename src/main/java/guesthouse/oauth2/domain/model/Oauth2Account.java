package guesthouse.oauth2.domain.model;

import guesthouse.common.domain.TimeEntity;
import guesthouse.oauth2.domain.vo.Provider;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * 인증 제공자와 socialId를 게하르방 회원 ID에 연결한다. Apple refresh token은 암호문으로만 저장하며 provider와 socialId 조합은 유일해야 한다.
 */
@Entity
@Table(name = "oauth2account", uniqueConstraints = @UniqueConstraint(
        name = "uk_oauth2_account_provider_social_id",
        columnNames = {"provider", "social_id"}
))
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Oauth2Account extends TimeEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private Provider provider;

    @Column(name = "social_id", nullable = false)
    private String socialId;

    @Column(columnDefinition = "TEXT")
    private String appleRefreshToken;

    public void updateAppleRefreshToken(String encryptedToken) {
        this.appleRefreshToken = encryptedToken;
    }

    @Builder
    public Oauth2Account(Long userId, Provider provider, String socialId) {
        this.userId = userId;
        this.provider = provider;
        this.socialId = socialId;
    }
}
