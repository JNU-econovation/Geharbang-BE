package guesthouse.application.dto.response;

import java.util.List;

/**
 * 지원서 응답으로 내려줄 값을 묶는다.
 */
public record ImagesSaveResponse(
        List<String> imageUrl
) {
}
