package guesthouse.notification.exception;

import guesthouse.common.exception.ErrorCode;

/**
 * 알림 처리 중 발생하는 실패를 오류 코드와 응답 상태로 구분한다.
 */
public enum NotificationErrorCode implements ErrorCode {

    NOT_FOUND("알림이 존재하지 않습니다.", 404),
    ;

    private final String message;
    private final int statusCode;

    NotificationErrorCode(String message, int statusCode) {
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
