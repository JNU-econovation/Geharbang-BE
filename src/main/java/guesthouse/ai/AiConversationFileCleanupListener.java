package guesthouse.ai;

import guesthouse.user.service.WithdrawalFileCleanup;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionalEventListener;

/** DB 삭제가 확정된 파일만 정리한다. 실패한 작업은 영구 큐에 남겨 스케줄러가 재시도한다. */
@Component
@RequiredArgsConstructor
@Slf4j
public class AiConversationFileCleanupListener {
    private final WithdrawalFileCleanup fileCleanup;

    @TransactionalEventListener
    public void cleanup(AiChatService.FilesQueued event) {
        try {
            fileCleanup.cleanupAfterCommit();
        } catch (RuntimeException error) {
            log.warn("AI conversation files remain queued for retry", error);
        }
    }
}
