package guesthouse.guestHousePost.dto.response;

import java.util.List;

/**
 * 숙소 게시글 응답으로 내려줄 값을 묶는다.
 */
public record OwnerGuestHousePostsResponse(
        List<OwnerGuestHousePostDto> guestHousePosts
) {
}
