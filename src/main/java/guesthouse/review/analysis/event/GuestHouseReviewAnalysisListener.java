package guesthouse.review.analysis.event;

import guesthouse.review.analysis.service.ReviewAnalysisService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

/**
 * 숙소 처리에 사용하는 GuestHouseReviewAnalysisListener.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class GuestHouseReviewAnalysisListener {

    private final ReviewAnalysisService reviewAnalysisService;

    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void refresh(GuestHouseReviewChangedEvent event) {
        try {
            reviewAnalysisService.refreshGuestHouseReviewAnalysis(event.guestHousePostId());
        } catch (Exception exception) {
            log.error("Failed to refresh review analysis: guestHousePostId={}",
                    event.guestHousePostId(), exception);
        }
    }
}
