package guesthouse.guestHousePost.dto.request;

import guesthouse.guestHousePost.domain.vo.Status;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

/**
 * 숙소 요청에 전달할 값을 묶는다.
 */
@Schema(name = "GuestHouseChangeStatusRequest")
public record ChangeStatusRequest(
        @NotNull
        @Schema(description = "변경할 게시글 상태", example = "ACTIVE")
        Status status
) {
}
