package guesthouse.oauth2.exception;

import guesthouse.common.exception.ErrorCode;

/**
 * 소셜 인증 처리 중 발생하는 실패를 오류 코드와 응답 상태로 구분한다.
 */
public enum AuthErrorCode implements ErrorCode {

    LOGIN_REQUIRED("로그인이 필요합니다."),
    INVALID_AUTH_HEADER("인증 헤더 형식이 잘못되었습니다. Bearer로 시작해주세요."),
    TOKEN_EXPIRED("토큰이 만료되었습니다."),
    INVALID_TOKEN_SUBJECT("토큰의 용도가 올바르지 않습니다"),
    INVALID_TOKEN("유효하지 않는 토큰입니다."),
    GOOGLE_TOKEN_PARSE_FAILED("구글 토큰 파싱에 실패하였습니다.", 500),
    APPLE_LOGIN_INVALID_REQUEST("Apple 로그인 요청이 올바르지 않습니다."),
    APPLE_TOKEN_INVALID("Apple 인증 토큰이 유효하지 않습니다."),
    APPLE_NONCE_MISMATCH("Apple 로그인 요청의 nonce가 일치하지 않습니다."),
    APPLE_TOKEN_EXCHANGE_FAILED("Apple 인증 코드 교환에 실패했습니다."),
    APPLE_CONFIGURATION_MISSING("Apple 로그인 서버 설정이 완료되지 않았습니다.", 503),
    APPLE_PUBLIC_KEY_UNAVAILABLE("Apple 공개키를 가져올 수 없습니다.", 503),
    APPLE_TOKEN_REVOCATION_FAILED("Apple 연결 해제에 실패했습니다. 잠시 후 다시 시도해 주세요.", 503),
    APPLE_REAUTHENTICATION_REQUIRED("Apple로 다시 로그인한 후 회원 탈퇴를 진행해 주세요.", 409);

    private final String message;
    private final int statusCode;

    AuthErrorCode(String message, int statusCode) {
        this.message = message;
        this.statusCode = statusCode;
    }

    AuthErrorCode(String message) {
        this(message, 401);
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
