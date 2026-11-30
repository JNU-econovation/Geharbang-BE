package guesthouse.ai.dto;

import java.util.Map;

/**
 * AI 채팅 응답으로 내려줄 값을 묶는다.
 */
public record AiChatGatewayResponse(
        String sessionId,
        String answer,
        String domain,
        double confidence,
        Map<String, Object> context
) {
    public AiChatResponse toPublicResponse() {
        return new AiChatResponse(sessionId, answer, domain, confidence);
    }
}
