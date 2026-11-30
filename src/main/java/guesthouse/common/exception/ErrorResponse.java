package guesthouse.common.exception;

import lombok.Getter;

/**
 * 서버 공통 응답으로 내려줄 값을 묶는다.
 */
@Getter
public class ErrorResponse {

    private final String errorCode;
    private final String errorMessage;

    public ErrorResponse(String errorCode, String errorMessage) {
        this.errorCode = errorCode;
        this.errorMessage = errorMessage;
    }

}
