package guesthouse.chat.dto.response;

import java.util.List;

/**
 * 채팅 메시지 응답으로 내려줄 값을 묶는다.
 */
public record ChatMessagesResponse(
        List<ChatMessageDto> messages
) {
}
