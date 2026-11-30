package guesthouse.ai.dto;

import guesthouse.ai.domain.AiConversation;

import java.time.LocalDateTime;

/**
 * AI 대화 조회·전달에 필요한 값을 묶는다.
 */
public record AiConversationSummary(
        String sessionId,
        String title,
        String lastMessage,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
    public static AiConversationSummary from(AiConversation conversation) {
        return new AiConversationSummary(
                conversation.getSessionId(),
                conversation.getTitle(),
                conversation.getLastMessage(),
                conversation.getCreatedAt(),
                conversation.getUpdatedAt()
        );
    }
}
