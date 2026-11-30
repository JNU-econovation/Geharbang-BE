package guesthouse.certificate.exception;

import guesthouse.common.exception.ErrorCode;
import guesthouse.common.exception.GuestHouseException;

/**
 * 사장님 인증 처리 중 발생하는 실패를 오류 코드와 응답 상태로 구분한다.
 */
public class CertificateException extends GuestHouseException {

    public CertificateException(ErrorCode errorCode) {
        super(errorCode);
    }

    public CertificateException(ErrorCode errorCode, Throwable cause) {
        super(errorCode, cause);
    }
}
