package guesthouse.application.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

/**
 * 질문 답변 조회·전달에 필요한 값을 묶는다.
 */
public record QuestionAnswerDTO(
        @Positive
        Long questionId,

        @NotNull
        @NotBlank
        String content
) {
}
