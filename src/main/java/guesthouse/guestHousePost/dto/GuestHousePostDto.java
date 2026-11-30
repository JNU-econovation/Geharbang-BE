package guesthouse.guestHousePost.dto;

import guesthouse.guestHousePost.domain.model.GuestHousePost;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 숙소 게시글 조회·전달에 필요한 값을 묶는다.
 */
@Getter
@AllArgsConstructor
@NoArgsConstructor
public class GuestHousePostDto {

    private Long id;
    private String guestHouseName;
    private List<String> tags;
    private String region;
    private Boolean isWished;
    private String imageUrl;

    public static GuestHousePostDto of(GuestHousePost guestHousePost, boolean isWished, String imageUrl) {
        return new GuestHousePostDto(
                guestHousePost.getId(),
                guestHousePost.getGuestHouseName(),
                guestHousePost.getMoods().stream().map(Enum::name).toList(),
                guestHousePost.getRegion().name(),
                isWished,
                imageUrl
                );

    }
}
