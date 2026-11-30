package guesthouse.notification.dto.request;

/**
 * 알림 수신 설정 요청에 전달할 값을 묶는다.
 */
public record NotificationSettingUpdateRequest(Boolean pushEnabled, Boolean chatPushEnabled) {}
