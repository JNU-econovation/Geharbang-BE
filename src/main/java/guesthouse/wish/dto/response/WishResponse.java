package guesthouse.wish.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 찜 응답으로 내려줄 값을 묶는다.
 */
@Schema(description = "찜 응답")
public record WishResponse(
        @Schema(description = "찜 ID", example = "1")
        Long wishId
) {

}
