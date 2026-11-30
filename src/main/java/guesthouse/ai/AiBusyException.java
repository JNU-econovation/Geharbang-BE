package guesthouse.ai;

/** 추론을 시작하지 못한 혼잡 응답만 재시도 가능한 오류로 구분한다. */
public class AiBusyException extends RuntimeException {
    public AiBusyException() {
        super("AI 요청이 많아 잠시 기다려 주세요. 잠시 후 다시 시도할 수 있어요.");
    }
}
