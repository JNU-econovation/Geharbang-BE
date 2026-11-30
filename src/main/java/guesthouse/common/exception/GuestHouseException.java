package guesthouse.common.exception;

/**
 * 숙소 처리 중 발생하는 실패를 오류 코드와 응답 상태로 구분한다.
 */
public class GuestHouseException extends RuntimeException {

    private final ErrorCode errorCode;

    public GuestHouseException(ErrorCode errorCode) {
        super(errorCode.getMessage());
        this.errorCode = errorCode;
    }

    public GuestHouseException(ErrorCode errorCode, Throwable cause) {
        super(errorCode.getMessage(), cause);
        this.errorCode = errorCode;
    }

    public ErrorCode getErrorCode() {
        return errorCode;
    }

}
