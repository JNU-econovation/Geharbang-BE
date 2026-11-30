package guesthouse.certificate.exception;

import guesthouse.common.exception.ErrorCode;

/**
 * 사장님 인증 처리 중 발생하는 실패를 오류 코드와 응답 상태로 구분한다.
 */
public enum CertificateErrorCode implements ErrorCode {

    FILE_TYPE_NOT_SUPPORTED("파일타입을 확인해주세요"),
    FILE_UPLOAD_FAILED("인증서 파일 저장에 실패하였습니다.", 500),
    NOT_FOUND("인증서 요청 기록을 찾을 수 없습니다.", 404)
    ;

    private final String message;
    private final int statusCode;

    CertificateErrorCode(String message, int statusCode) {
        this.message = message;
        this.statusCode = statusCode;
    }

    CertificateErrorCode(String message) {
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
