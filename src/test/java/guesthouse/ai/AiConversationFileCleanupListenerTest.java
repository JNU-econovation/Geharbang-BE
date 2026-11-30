package guesthouse.ai;

import guesthouse.user.service.WithdrawalFileCleanup;
import org.junit.jupiter.api.Test;
import static org.mockito.Mockito.*;
import static org.assertj.core.api.Assertions.*;

class AiConversationFileCleanupListenerTest {
    @Test
    void cleanupFailureDoesNotTurnCommittedDeletionIntoAnApiFailure() {
        var cleanup = mock(WithdrawalFileCleanup.class);
        doThrow(new IllegalStateException("isolated storage failure")).when(cleanup).cleanupAfterCommit();
        assertThatCode(() -> new AiConversationFileCleanupListener(cleanup).cleanup(new AiChatService.FilesQueued()))
                .doesNotThrowAnyException();
        verify(cleanup).cleanupAfterCommit();
    }
}
