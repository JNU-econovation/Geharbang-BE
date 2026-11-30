package guesthouse.oauth2.domain.model;

import guesthouse.common.domain.TimeEntity;
import guesthouse.oauth2.domain.vo.Provider;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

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
