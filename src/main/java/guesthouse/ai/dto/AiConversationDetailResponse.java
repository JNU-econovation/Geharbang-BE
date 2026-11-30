package guesthouse.ai.dto;

import java.util.List;

/**
 * AI 대화 응답으로 내려줄 값을 묶는다.
 */
public record AiConversationDetailResponse(
        String sessionId,
        String title,
        List<AiConversationMessageResponse> messages
) {
}
