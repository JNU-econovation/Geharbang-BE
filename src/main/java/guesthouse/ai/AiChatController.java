package guesthouse.ai;

import guesthouse.ai.dto.AiChatRequest;
import guesthouse.ai.dto.AiChatResponse;
import guesthouse.ai.dto.AiConversationDetailResponse;
import guesthouse.ai.dto.AiConversationSummary;
import guesthouse.common.annotation.UserId;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * 텍스트·이미지 질문과 로그인 회원의 대화 조회·삭제 API를 제공한다. 이미지 질문은 크기와 MIME, 실제 파일 시그니처를 검사한다.
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/ai")
public class AiChatController {

    private static final long MAX_IMAGE_SIZE = 5 * 1024 * 1024;
    private static final Set<String> SUPPORTED_IMAGE_TYPES = Set.of(
            "image/jpeg",
            "image/jpg",
            "image/pjpeg",
            "image/png",
            "image/webp",
            "image/heic",
            "image/heif"
    );

    private final AiChatClient aiChatClient;
    private final AiChatService aiChatService;

    @GetMapping("/health")
    @io.swagger.v3.oas.annotations.Operation(summary = "AI 서버 상태 확인")
    public ResponseEntity<Map<String, Object>> health() {
        return ResponseEntity.ok(aiChatClient.health());
    }

    @PostMapping("/chat")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "AI 답변", content = @io.swagger.v3.oas.annotations.media.Content(mediaType = "application/json", schema = @io.swagger.v3.oas.annotations.media.Schema(implementation = AiChatResponse.class)))
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "503", description = "추론 대기 5초 초과 시 AI_BUSY와 Retry-After: 5 반환. 일반 연결 오류는 자동 재시도하지 않습니다.", content = @io.swagger.v3.oas.annotations.media.Content(schema = @io.swagger.v3.oas.annotations.media.Schema(implementation = AiChatExceptionHandler.BusyResponse.class)))
    @io.swagger.v3.oas.annotations.Operation(summary = "AI 텍스트 질문", description = "예: 애월에서 1박 3만원 이하인 조용한 숙소 추천해줘. 첫 질문은 sessionId를 생략하고 후속 질문에는 이전 응답의 sessionId를 전달합니다. 로그인 대화만 DB에 저장합니다.")
    public ResponseEntity<AiChatResponse> chat(
            @UserId(required = false) Long userId,
            @Valid @RequestBody AiChatRequest request
    ) {
        return ResponseEntity.ok(aiChatService.chat(userId, request));
    }

    @PostMapping(value = "/chat/image", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "이미지 질문의 AI 답변", content = @io.swagger.v3.oas.annotations.media.Content(mediaType = "application/json", schema = @io.swagger.v3.oas.annotations.media.Schema(implementation = AiChatResponse.class)))
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "503", description = "추론 대기 5초 초과 시 AI_BUSY와 Retry-After: 5 반환. 혼잡으로 거절된 이미지는 저장하지 않습니다.", content = @io.swagger.v3.oas.annotations.media.Content(schema = @io.swagger.v3.oas.annotations.media.Schema(implementation = AiChatExceptionHandler.BusyResponse.class)))
    @io.swagger.v3.oas.annotations.Operation(summary = "AI 이미지 질문", description = "multipart/form-data로 image와 message를 전송합니다. 이미지 최대 5MB, JPEG·PNG·WebP·HEIC/HEIF를 허용하며 MIME과 파일 내용을 검사합니다.")
    public ResponseEntity<AiChatResponse> chatWithImage(
            @UserId(required = false) Long userId,
            @RequestPart("message") String message,
            @RequestPart(value = "sessionId", required = false) String sessionId,
            @RequestPart("image") MultipartFile image
    ) {
        validateImageChatRequest(message, image);
        String normalizedSessionId = sessionId == null || sessionId.isBlank()
                ? null
                : sessionId;
        return ResponseEntity.ok(aiChatService.chatWithImage(
                userId,
                new AiChatRequest(message, normalizedSessionId),
                image
        ));
    }

    @GetMapping("/conversations")
    @io.swagger.v3.oas.annotations.Operation(summary = "내 AI 대화 목록 조회")
    public ResponseEntity<List<AiConversationSummary>> getConversations(@UserId Long userId) {
        return ResponseEntity.ok(aiChatService.getConversations(userId));
    }

    @GetMapping("/conversations/{sessionId}")
    @io.swagger.v3.oas.annotations.Operation(summary = "내 AI 대화 복원")
    public ResponseEntity<AiConversationDetailResponse> getConversation(
            @UserId Long userId,
            @PathVariable String sessionId
    ) {
        return ResponseEntity.ok(aiChatService.getConversation(userId, sessionId));
    }

    @DeleteMapping("/conversations/{sessionId}")
    @io.swagger.v3.oas.annotations.Operation(summary = "내 AI 대화 삭제", description = "본인 소유 대화·메시지를 삭제하고 첨부 파일 정리를 등록합니다. 커밋 후 즉시 파일 정리를 시도하며 실패 시 기본 60초 주기로 재시도합니다. 다른 기록이 참조하는 파일은 보존합니다. 로그인 문맥은 AI 메모리에 보관하지 않습니다. 성공 시 204입니다.")
    public ResponseEntity<Void> deleteConversation(
            @UserId Long userId,
            @PathVariable String sessionId
    ) {
        aiChatService.deleteConversation(userId, sessionId);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/chat/{sessionId}")
    @io.swagger.v3.oas.annotations.Operation(summary = "AI 메모리 대화 초기화", description = "RAG 메모리 대화 상태를 초기화합니다. DB 대화 기록 삭제는 별도 API입니다. 성공 시 204입니다.")
    public ResponseEntity<Void> reset(@PathVariable String sessionId) {
        aiChatClient.reset(sessionId);
        return ResponseEntity.noContent().build();
    }

    private void validateImageChatRequest(String message, MultipartFile image) {
        if (message == null || message.isBlank() || message.length() > 1000) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "질문을 입력해 주세요.");
        }
        if (image == null || image.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "이미지 파일이 필요합니다.");
        }
        if (image.getSize() > MAX_IMAGE_SIZE) {
            throw new ResponseStatusException(HttpStatus.PAYLOAD_TOO_LARGE, "이미지는 5MB 이하만 가능합니다.");
        }
        String contentType = image.getContentType() == null
                ? ""
                : image.getContentType().split(";", 2)[0].trim().toLowerCase(Locale.ROOT);
        if (!SUPPORTED_IMAGE_TYPES.contains(contentType)) {
            throw new ResponseStatusException(HttpStatus.UNSUPPORTED_MEDIA_TYPE, "지원하지 않는 이미지 형식입니다.");
        }
        try {
            if (!AiChatImageValidator.matchesContentType(image.getBytes(), contentType)) {
                throw new ResponseStatusException(
                        HttpStatus.UNSUPPORTED_MEDIA_TYPE,
                        "파일 내용과 이미지 형식이 일치하지 않습니다."
                );
            }
        } catch (IOException error) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "이미지 파일을 읽을 수 없습니다.", error);
        }
    }
}
