package guesthouse.review.dto.response;

/**
 * 리뷰 응답으로 내려줄 값을 묶는다.
 */
public record ReviewSummaryResponse(
        double averageRating,
        long reviewCount,
        boolean hasMyReview,
        boolean canWriteReview
) {
}
