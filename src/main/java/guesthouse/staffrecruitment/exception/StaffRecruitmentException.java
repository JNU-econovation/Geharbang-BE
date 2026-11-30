package guesthouse.staffrecruitment.exception;

import guesthouse.common.exception.ErrorCode;
import guesthouse.common.exception.GuestHouseException;

/**
 * 스텝 공고 처리 중 발생하는 실패를 오류 코드와 응답 상태로 구분한다.
 */
public class StaffRecruitmentException extends GuestHouseException {

    public StaffRecruitmentException(ErrorCode errorCode) {
        super(errorCode);
    }
}
