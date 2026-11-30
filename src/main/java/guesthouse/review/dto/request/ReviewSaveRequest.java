package guesthouse.review.dto.request;

import java.util.List;

/**
 * 리뷰 요청에 전달할 값을 묶는다.
 */
public record ReviewSaveRequest(
        double rating,
        String content,
        List<String> imageUrls
) {
}
