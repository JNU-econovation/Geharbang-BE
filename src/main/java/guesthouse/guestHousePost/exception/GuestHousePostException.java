package guesthouse.guestHousePost.exception;

import guesthouse.common.exception.ErrorCode;
import guesthouse.common.exception.GuestHouseException;

/**
 * 숙소 게시글 처리 중 발생하는 실패를 오류 코드와 응답 상태로 구분한다.
 */
public class GuestHousePostException extends GuestHouseException {

    public GuestHousePostException(ErrorCode errorCode) {
        super(errorCode);
    }
}
