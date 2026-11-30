package guesthouse.ai.dto;

import java.util.Map;

/**
 * AI 채팅 요청에 전달할 값을 묶는다.
 */
public record AiChatGatewayRequest(
        String message,
        String sessionId,
        Map<String, Object> context,
        boolean stateless
) {
    public AiChatGatewayRequest(String message, String sessionId, Map<String, Object> context) {
        this(message, sessionId, context, false);
    }
}
