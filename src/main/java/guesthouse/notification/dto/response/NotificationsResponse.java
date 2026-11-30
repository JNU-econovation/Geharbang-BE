package guesthouse.notification.dto.response;

import java.util.List;

/**
 * 알림 응답으로 내려줄 값을 묶는다.
 */
public record NotificationsResponse(
        List<NotificationDto> notifications
) {
}
