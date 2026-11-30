package guesthouse.oauth2.exception;

import guesthouse.common.exception.ErrorCode;
import guesthouse.common.exception.GuestHouseException;

/**
 * 소셜 인증 처리 중 발생하는 실패를 오류 코드와 응답 상태로 구분한다.
 */
public class AuthenticationException extends GuestHouseException {

    public AuthenticationException(ErrorCode errorCode) {
        super(errorCode);
    }

    public AuthenticationException(ErrorCode errorCode, Throwable cause) {
        super(errorCode, cause);
    }


}
