package guesthouse.notification.dto.response;

import guesthouse.notification.domain.model.Notification;
import guesthouse.notification.domain.vo.NotificationTargetType;
import guesthouse.notification.domain.vo.NotificationType;

import java.time.LocalDateTime;

/**
 * 알림 조회·전달에 필요한 값을 묶는다.
 */
public record NotificationDto(
        Long id,
        NotificationType type,
        String title,
        String content,
        NotificationTargetType targetType,
        Long targetId,
        Boolean isRead,
        LocalDateTime createdAt
) {
    public static NotificationDto from(Notification notification) {
        return new NotificationDto(
                notification.getId(),
                notification.getType(),
                notification.getTitle(),
                notification.getContent(),
                notification.getTargetType(),
                notification.getTargetId(),
                notification.getIsRead(),
                notification.getCreatedAt()
        );
    }
}
