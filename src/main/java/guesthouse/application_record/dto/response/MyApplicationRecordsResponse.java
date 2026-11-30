package guesthouse.application_record.dto.response;

import guesthouse.application_record.dto.ApplicationRecordDTO;

import java.util.List;

/**
 * 공고 지원 내역 응답으로 내려줄 값을 묶는다.
 */
public record MyApplicationRecordsResponse(
        List<ApplicationRecordDTO> applicationRecords
) {
}
