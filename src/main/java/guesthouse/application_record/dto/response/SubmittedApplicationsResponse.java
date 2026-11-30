package guesthouse.application_record.dto.response;

import java.util.List;

/**
 * 지원서 응답으로 내려줄 값을 묶는다.
 */
public record SubmittedApplicationsResponse(
        String title,
        List<SubmittedApplicationDto> submittedApplications
) {
}
