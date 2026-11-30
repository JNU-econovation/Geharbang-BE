package guesthouse.staffrecruitment.dto.response;

import java.util.List;

/**
 * 스텝 공고 응답으로 내려줄 값을 묶는다.
 */
public record StaffRecruitmentAiDataResponse(
        List<Item> staffRecruitments
) {
    public record Item(
            Long id,
            StaffRecruitmentDetailsResponse details,
            double averageRating,
            long reviewCount
    ) { }
}
