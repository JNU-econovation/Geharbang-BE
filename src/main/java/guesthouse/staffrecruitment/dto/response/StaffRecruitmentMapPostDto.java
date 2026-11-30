package guesthouse.staffrecruitment.dto.response;

import guesthouse.staffrecruitment.domain.model.Contact;
import guesthouse.staffrecruitment.domain.model.StaffRecruitment;

import java.util.List;

/**
 * 스텝 공고 조회·전달에 필요한 값을 묶는다.
 */
public record StaffRecruitmentMapPostDto(
        Long id,
        String title,
        String guestHouseName,
        String address,
        double[] coordinates,
        String region,
        List<String> representativeImageUrls,
        String webSite,
        String instagramId,
        String phoneNumber,
        Boolean isWished
) {

    public static StaffRecruitmentMapPostDto of(
            StaffRecruitment recruitment,
            List<String> representativeImageUrls,
            Boolean isWished
    ) {
        Contact contact = recruitment.getContact();

        return new StaffRecruitmentMapPostDto(
                recruitment.getId(),
                recruitment.getTitle(),
                recruitment.getGuestHouseName(),
                getAddress(recruitment.getRoadNameAddress(), recruitment.getLotNumberAddress()),
                new double[]{recruitment.getCoordinates().getX(), recruitment.getCoordinates().getY()},
                recruitment.getRegion().name(),
                representativeImageUrls,
                contact == null ? "" : contact.getWebSite(),
                contact == null ? "" : contact.getInstagramId(),
                contact == null ? "" : contact.getPhoneNumber(),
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
