package guesthouse.application.exception;

import guesthouse.common.exception.ErrorCode;

/**
 * 지원서 처리 중 발생하는 실패를 오류 코드와 응답 상태로 구분한다.
 */
public enum ApplicationErrorCode implements ErrorCode {
    NOT_FOUND("지원서를 찾을 수 없습니다.", 404);

    private final String message;
    private final int statusCode;

    ApplicationErrorCode(String message, int statusCode) {
        this.message = message;
        this.statusCode = statusCode;
    }

    @Override
    public String getMessage() {
        return message;
    }

    @Override
    public int getStatus() {
        return statusCode;
    }

    @Override
    public String getErrorCode() {
        return this.name();
    }
}
