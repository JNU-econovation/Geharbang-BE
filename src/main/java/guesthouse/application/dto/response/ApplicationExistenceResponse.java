package guesthouse.application.dto.response;

/**
 * 지원서 응답으로 내려줄 값을 묶는다.
 */
public record ApplicationExistenceResponse (
        Boolean isExist
) {
}
