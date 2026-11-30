package guesthouse.ai.dto;

/**
 * AI 채팅 응답으로 내려줄 값을 묶는다.
 */
public record AiChatResponse(
        String sessionId,
        String answer,
        String domain,
        double confidence
) {
}
