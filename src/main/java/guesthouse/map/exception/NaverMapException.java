package guesthouse.map.exception;

import guesthouse.common.exception.ErrorCode;
import guesthouse.common.exception.GuestHouseException;

/**
 * 지도 처리 중 발생하는 실패를 오류 코드와 응답 상태로 구분한다.
 */
public class NaverMapException extends GuestHouseException {

    public NaverMapException(ErrorCode errorCode) {
        super(errorCode);
    }

    public NaverMapException(ErrorCode errorCode, Throwable cause) {
        super(errorCode, cause);
    }
}
