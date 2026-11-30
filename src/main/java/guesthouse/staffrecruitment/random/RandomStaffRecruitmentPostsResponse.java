package guesthouse.staffrecruitment.random;

import guesthouse.staffrecruitment.dto.response.StaffRecruitmentPostDto;

import java.util.List;

/**
 * 스텝 공고 응답으로 내려줄 값을 묶는다.
 */
public record RandomStaffRecruitmentPostsResponse(
        List<RandomStaffRecruitmentPostDto> staffRecruitmentPosts
) { }
