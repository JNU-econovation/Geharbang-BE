package guesthouse.ai.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * AI 채팅 요청에 전달할 값을 묶는다.
 */
public record AiChatRequest(
        @NotBlank
        @Size(max = 1000)
        @io.swagger.v3.oas.annotations.media.Schema(description = "질문 내용. 최대 1000자", example = "애월에서 한 달 일할 스텝 공고를 추천해줘")
        String message,
        @Size(max = 100)
        @io.swagger.v3.oas.annotations.media.Schema(description = "첫 요청은 생략. 후속 질문은 이전 응답의 sessionId를 그대로 전달", example = "11111111-1111-4111-8111-111111111111", nullable = true)
        String sessionId
) {
}
