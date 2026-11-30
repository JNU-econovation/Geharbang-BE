package guesthouse.guestHousePost.dto.response;

import java.util.List;

/**
 * 숙소 응답으로 내려줄 값을 묶는다.
 */
public record GuestHouseAiDataResponse(
        List<Item> guestHouses
) {
    public record Item(
            Long id,
            GuestHousePostDetailsResponse details
    ) { }
}
