package guesthouse.ai;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice(assignableTypes = AiChatController.class)
public class AiChatExceptionHandler {
    @ExceptionHandler(AiBusyException.class)
    public ResponseEntity<BusyResponse> busy(AiBusyException error) {
        return ResponseEntity.status(503)
                .header("Retry-After", "5")
                .body(new BusyResponse("AI_BUSY", error.getMessage(), 5));
    }

    public record BusyResponse(String errorCode, String errorMessage, int retryAfterSeconds) {}
}
