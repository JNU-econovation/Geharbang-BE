package guesthouse.notification.domain.model;

import guesthouse.common.domain.TimeEntity;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * 알림 수신 설정 데이터를 저장하는 엔티티. 식별자와 저장 컬럼은 아래 매핑에 정의되어 있다.
 */
@Getter
@Entity
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class NotificationSetting extends TimeEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private Long userId;

    @Column(nullable = false)
    private Boolean pushEnabled;

    @Column(nullable = false)
    private Boolean chatPushEnabled;

    public NotificationSetting(Long userId) {
        this.userId = userId;
        this.pushEnabled = true;
        this.chatPushEnabled = true;
    }

    public void update(Boolean pushEnabled, Boolean chatPushEnabled) {
        if (pushEnabled != null) {
            this.pushEnabled = pushEnabled;
        }
        if (chatPushEnabled != null) {
            this.chatPushEnabled = chatPushEnabled;
        }
    }
}
