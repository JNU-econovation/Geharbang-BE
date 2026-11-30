package guesthouse.application.dto.requset;

import guesthouse.application.dto.QuestionAnswerDTO;
import jakarta.validation.Valid;

import java.util.List;

/**
 * 지원서 요청에 전달할 값을 묶는다.
 */
public record ApplicationApplyRequest(
        @Valid
        List<QuestionAnswerDTO> answers
) {
}
