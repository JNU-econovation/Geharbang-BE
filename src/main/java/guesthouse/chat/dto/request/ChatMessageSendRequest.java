package guesthouse.chat.dto.request;

import jakarta.validation.constraints.NotBlank;
import org.hibernate.validator.constraints.Length;

/**
 * 채팅 메시지 요청에 전달할 값을 묶는다.
 */
public record ChatMessageSendRequest(
        @NotBlank
        @Length(max = 1000)
        String content
) {
}
