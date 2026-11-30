package guesthouse.application_record.dto.response;

/**
 * 공고 지원 내역 조회·전달에 필요한 값을 묶는다.
 */
public record ApplicationRecordQuestionDto(
        String question,
        String answer
) {

}
