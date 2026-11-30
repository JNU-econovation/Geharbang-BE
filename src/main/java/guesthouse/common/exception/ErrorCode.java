package guesthouse.common.exception;

/**
 * 서버 공통 처리 중 발생하는 실패를 오류 코드와 응답 상태로 구분한다.
 */
public interface ErrorCode {

    String getMessage();
    int getStatus();
    String getErrorCode();

}
