package guesthouse.review.dto.response;

import java.util.List;

/**
 * 리뷰 응답으로 내려줄 값을 묶는다.
 */
public record ReviewsResponse(
        List<ReviewResponse> reviews
) {
}
