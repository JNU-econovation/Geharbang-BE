package guesthouse.guestHousePost.exception;

import guesthouse.common.exception.ErrorCode;

/**
 * 숙소 게시글 처리 중 발생하는 실패를 오류 코드와 응답 상태로 구분한다.
 */
public enum GuestHousePostErrorCode implements ErrorCode {

    NOT_FOUND("게스트하우스 게시글이 존재하지 않습니다.", 404),
    ;

    private final String message;
    private final int statusCode;

    GuestHousePostErrorCode(String message, int statusCode) {
        this.message = message;
        this.statusCode = statusCode;
    }

    GuestHousePostErrorCode(String message) {
        this(message, 400);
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
