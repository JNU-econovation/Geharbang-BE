package guesthouse.notification.dto.response;

/**
 * 알림 응답으로 내려줄 값을 묶는다.
 */
public record UnreadNotificationCountResponse(
        long unreadCount
) {
}
