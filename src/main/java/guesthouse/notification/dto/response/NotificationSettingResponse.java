package guesthouse.notification.dto.response;

import guesthouse.notification.domain.model.NotificationSetting;

/**
 * 알림 수신 설정 응답으로 내려줄 값을 묶는다.
 */
public record NotificationSettingResponse(Boolean pushEnabled, Boolean chatPushEnabled) {

    public static NotificationSettingResponse from(NotificationSetting setting) {
        return new NotificationSettingResponse(setting.getPushEnabled(), setting.getChatPushEnabled());
    }
}
