package guesthouse.notification.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

/**
 * 푸시 토큰 요청에 전달할 값을 묶는다.
 */
public record PushTokenRegisterRequest(
        @NotBlank String token,
        @NotBlank @Pattern(regexp = "ios|android") String platform
) {
}
