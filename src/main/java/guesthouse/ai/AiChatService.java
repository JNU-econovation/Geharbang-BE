package guesthouse.ai;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import guesthouse.ai.domain.AiConversation;
import guesthouse.ai.domain.AiConversationMessage;
import guesthouse.ai.dto.AiChatGatewayRequest;
import guesthouse.ai.dto.AiChatGatewayResponse;
import guesthouse.ai.dto.AiChatRequest;
import guesthouse.ai.dto.AiChatResponse;
import guesthouse.ai.dto.AiConversationDetailResponse;
import guesthouse.ai.dto.AiConversationMessageResponse;
import guesthouse.ai.dto.AiConversationSummary;
import guesthouse.ai.repository.AiConversationMessageRepository;
import guesthouse.ai.repository.AiConversationRepository;
import guesthouse.application.service.ImageService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.context.ApplicationEventPublisher;
import guesthouse.user.service.WithdrawalFileCleanup;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * 로그인 문맥을 소유자별 DB에서 복원하고 질문·답변을 함께 저장한다. 대화 삭제와 첨부 파일 삭제 작업도 한 트랜잭션으로 묶는다.
 */
@Service
@RequiredArgsConstructor
public class AiChatService {

    private static final int TITLE_MAX_LENGTH = 40;
    private static final int PREVIEW_MAX_LENGTH = 300;
    private static final TypeReference<Map<String, Object>> CONTEXT_TYPE = new TypeReference<>() {
    };

    private final AiChatClient aiChatClient;
    private final AiConversationRepository conversationRepository;
    private final AiConversationMessageRepository messageRepository;
    private final ObjectMapper objectMapper;
    private final ImageService imageService;
    private final WithdrawalFileCleanup fileCleanup;
    private final ApplicationEventPublisher events;
    private final TransactionTemplate transactions;

    public AiChatResponse chat(Long userId, AiChatRequest request) {
        return executeChat(userId, request, null, aiChatClient::chat);
    }

    public AiChatResponse chatWithImage(
            Long userId,
            AiChatRequest request,
            MultipartFile image
    ) {
        if (userId == null) {
            return executeChat(
                    null,
                    request,
                    null,
                    gatewayRequest -> aiChatClient.chatWithImage(gatewayRequest, image)
            );
        }

        return executeChat(
                userId,
                request,
                image,
                gatewayRequest -> aiChatClient.chatWithImage(gatewayRequest, image)
        );
    }

    private AiChatResponse executeChat(
            Long userId,
            AiChatRequest request,
            MultipartFile image,
            GatewayCall gatewayCall
    ) {
        if (userId == null) {
            return gatewayCall.execute(new AiChatGatewayRequest(
                    request.message(),
                    request.sessionId(),
                    null
            )).toPublicResponse();
        }

        Optional<AiConversation> savedConversation = request.sessionId() == null
                ? Optional.empty()
                : conversationRepository.findBySessionIdAndUserId(request.sessionId(), userId);

        AiChatGatewayResponse aiResponse = gatewayCall.execute(new AiChatGatewayRequest(
                request.message(),
                savedConversation.map(AiConversation::getSessionId).orElse(null),
                savedConversation.map(this::readContext).orElse(null),
                true
        ));

        // 추론하는 동안 DB 잠금을 유지하지 않는다. 저장 직전에 다시 잠가 삭제와 경합을 막는다.
        return transactions.execute(status -> saveReply(userId, request, image, savedConversation, aiResponse));
    }

    private AiChatResponse saveReply(Long userId, AiChatRequest request, MultipartFile image,
                                     Optional<AiConversation> previous, AiChatGatewayResponse aiResponse) {
        Optional<AiConversation> savedConversation = previous.map(conversation ->
                conversationRepository.findOwnedForUpdate(conversation.getSessionId(), userId)
                        .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "삭제된 AI 대화입니다.")));
        AiConversation conversation = savedConversation.orElseGet(() -> new AiConversation(
                userId,
                aiResponse.sessionId(),
                truncate(normalizeTitle(request.message()), TITLE_MAX_LENGTH),
                truncate(aiResponse.answer(), PREVIEW_MAX_LENGTH),
                writeContext(aiResponse.context())
        ));

        conversation.updateAfterAnswer(
                truncate(aiResponse.answer(), PREVIEW_MAX_LENGTH),
                writeContext(aiResponse.context())
        );
        // 혼잡으로 거절된 요청은 파일을 남기지 않는다. 재시도 성공 후 한 번만 저장한다.
        String imageUrl = image == null ? null : imageService.saveImage(image, userId);
        conversation = conversationRepository.save(conversation);

        messageRepository.saveAll(List.of(
                AiConversationMessage.user(
                        conversation.getId(),
                        request.message(),
                        imageUrl
                ),
                AiConversationMessage.assistant(
                        conversation.getId(),
                        aiResponse.answer(),
                        aiResponse.domain(),
                        aiResponse.confidence()
                )
        ));

        return aiResponse.toPublicResponse();
    }

    @Transactional(readOnly = true)
    public List<AiConversationSummary> getConversations(Long userId) {
        return conversationRepository.findAllByUserIdOrderByUpdatedAtDesc(userId).stream()
                .map(AiConversationSummary::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public AiConversationDetailResponse getConversation(Long userId, String sessionId) {
        AiConversation conversation = getOwnedConversation(userId, sessionId);
        List<AiConversationMessageResponse> messages = messageRepository
                .findAllByConversationIdOrderByIdAsc(conversation.getId())
                .stream()
                .map(AiConversationMessageResponse::from)
                .toList();
        return new AiConversationDetailResponse(
                conversation.getSessionId(),
                conversation.getTitle(),
                messages
        );
    }

    @Transactional
    public void deleteConversation(Long userId, String sessionId) {
        AiConversation conversation = conversationRepository.findOwnedForUpdate(sessionId, userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "AI 대화 기록을 찾을 수 없습니다."));
        List<String> imageUrls = messageRepository.findAllByConversationIdOrderByIdAsc(conversation.getId())
                .stream().map(AiConversationMessage::getImageUrl).filter(java.util.Objects::nonNull).distinct().toList();
        fileCleanup.enqueueUrls(imageUrls);
        messageRepository.deleteAllByConversationId(conversation.getId());
        conversationRepository.delete(conversation);
        if (!imageUrls.isEmpty()) events.publishEvent(new FilesQueued());
    }

    public record FilesQueued() {}

    private AiConversation getOwnedConversation(Long userId, String sessionId) {
        return conversationRepository.findBySessionIdAndUserId(sessionId, userId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "AI 대화 기록을 찾을 수 없습니다."
                ));
    }

    private Map<String, Object> readContext(AiConversation conversation) {
        if (conversation.getContextJson() == null || conversation.getContextJson().isBlank()) {
            return null;
        }
        try {
            return objectMapper.readValue(conversation.getContextJson(), CONTEXT_TYPE);
        } catch (JsonProcessingException error) {
            return null;
        }
    }

    private String writeContext(Map<String, Object> context) {
        if (context == null || context.isEmpty()) {
            return null;
        }
        try {
            return objectMapper.writeValueAsString(context);
        } catch (JsonProcessingException error) {
            throw new IllegalStateException("AI 대화 문맥을 저장할 수 없습니다.", error);
        }
    }

    private String normalizeTitle(String value) {
        return value.replaceAll("\\s+", " ").trim();
    }

    private String truncate(String value, int maxCodePoints) {
        int codePointCount = value.codePointCount(0, value.length());
        if (codePointCount <= maxCodePoints) {
            return value;
        }
        int endIndex = value.offsetByCodePoints(0, maxCodePoints);
        return value.substring(0, endIndex);
    }

    @FunctionalInterface
    private interface GatewayCall {
        AiChatGatewayResponse execute(AiChatGatewayRequest request);
    }
}
