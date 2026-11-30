package guesthouse.application_record.exception;

import guesthouse.common.exception.ErrorCode;
import guesthouse.common.exception.GuestHouseException;

/**
 * 공고 지원 내역 처리 중 발생하는 실패를 오류 코드와 응답 상태로 구분한다.
 */
public class ApplicationRecordException extends GuestHouseException {

    public ApplicationRecordException(ErrorCode errorCode) {
        super(errorCode);
    }
}
