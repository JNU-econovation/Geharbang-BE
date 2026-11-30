package guesthouse.notification.dto.response;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.Map;

/**
 * 알림 조회·전달에 필요한 값을 묶는다.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record ExpoPushTicket(
        String status,
        String id,
        String message,
        Map<String, String> details
) {
    public boolean isDeviceNotRegistered() {
        return "error".equals(status)
                && details != null
                && "DeviceNotRegistered".equals(details.get("error"));
    }
}
