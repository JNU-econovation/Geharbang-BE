package guesthouse.guestHousePost.dto.response;

import guesthouse.guestHousePost.domain.model.GuestHousePost;
import guesthouse.guestHousePost.domain.vo.Contact;

import java.util.List;

/**
 * 숙소 조회·전달에 필요한 값을 묶는다.
 */
public record GuestHouseMapPostDto(
        Long id,
        String guestHouseName,
        String address,
        double[] coordinates,
        String region,
        List<String> imageUrls,
        String webSite,
        String instagramId,
        String phoneNumber,
        String reservationUrl,
        Boolean isWished
) {

    public static GuestHouseMapPostDto of(GuestHousePost post, List<String> imageUrls, Boolean isWished) {
        Contact contact = post.getContact();

        return new GuestHouseMapPostDto(
                post.getId(),
                post.getGuestHouseName(),
                getAddress(post.getRoadNameAddress(), post.getLotNumberAddress()),
                new double[]{post.getCoordinates().getX(), post.getCoordinates().getY()},
                post.getRegion().name(),
                imageUrls,
                contact == null ? "" : contact.getWebSite(),
                contact == null ? "" : contact.getInstagramId(),
                contact == null ? "" : contact.getPhoneNumber(),
                contact == null ? "" : contact.getReservationUrl(),
                isWished
        );
    }

    private static String getAddress(String roadNameAddress, String lotNumberAddress) {
        if (roadNameAddress != null && !roadNameAddress.isBlank()) {
            return roadNameAddress;
        }
        return lotNumberAddress;
    }
}
