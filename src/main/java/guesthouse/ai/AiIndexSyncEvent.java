package guesthouse.ai;

/**
 * AI 처리에 사용하는 AiIndexSyncEvent.
 */
public record AiIndexSyncEvent(
        AiIndexDomain domain,
        Long entityId,
        AiIndexSyncAction action
) { }
