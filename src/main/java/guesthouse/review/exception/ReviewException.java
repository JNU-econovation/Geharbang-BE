package guesthouse.review.exception;

import guesthouse.common.exception.ErrorCode;
import guesthouse.common.exception.GuestHouseException;

/**
 * 리뷰 처리 중 발생하는 실패를 오류 코드와 응답 상태로 구분한다.
 */
public class ReviewException extends GuestHouseException {

    public ReviewException(ErrorCode errorCode) {
        super(errorCode);
    }
}
