package guesthouse.common.exception.message;

/**
 * 서버 공통 처리 중 발생하는 실패를 오류 코드와 응답 상태로 구분한다.
 */
public class ValidationMessage {
    public static final String NOT_VALID_PHONE_NUMBER_PATTERN = "핸드폰 번호 양식에 맞지 않습니다.";
    public static final String SELF_INTRODUCTION_LENGTH_EXCEEDED = "자기소개 내용은 최대 300글자까지만 가능합니다";
}
