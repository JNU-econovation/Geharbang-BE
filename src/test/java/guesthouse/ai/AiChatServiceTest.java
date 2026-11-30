package guesthouse.ai;

import com.fasterxml.jackson.databind.ObjectMapper;
import guesthouse.ai.domain.AiConversation;
import guesthouse.ai.domain.AiConversationMessage;
import guesthouse.ai.dto.AiChatGatewayRequest;
import guesthouse.ai.dto.AiChatGatewayResponse;
import guesthouse.ai.dto.AiChatRequest;
import guesthouse.ai.dto.AiChatResponse;
import guesthouse.ai.repository.AiConversationMessageRepository;
import guesthouse.ai.repository.AiConversationRepository;
import guesthouse.application.service.ImageService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AiChatServiceTest {

    @Test
    void deletionQueuesDistinctAttachmentsOnlyForOwnedConversation() {
        var conversation = new AiConversation(7L, "owned", "제목", "답변", null);
        org.springframework.test.util.ReflectionTestUtils.setField(conversation, "id", 1L);
        when(conversationRepository.findOwnedForUpdate("owned", 7L)).thenReturn(Optional.of(conversation));
        when(messageRepository.findAllByConversationIdOrderByIdAsc(1L)).thenReturn(List.of(
                AiConversationMessage.user(1L, "사진", "/images/application/123_7_test.jpg"),
                AiConversationMessage.user(1L, "사진", "/images/application/123_7_test.jpg")));
        aiChatService.deleteConversation(7L, "owned");
        verify(fileCleanup).enqueueUrls(List.of("/images/application/123_7_test.jpg"));
        verify(messageRepository).deleteAllByConversationId(1L);
        verify(conversationRepository).delete(conversation);
        verify(events).publishEvent(any(AiChatService.FilesQueued.class));
    }

    @Test
    void anotherUserCannotQueueFilesOrDeleteConversation() {
        org.assertj.core.api.Assertions.assertThatThrownBy(() -> aiChatService.deleteConversation(8L, "owned"))
                .isInstanceOf(org.springframework.web.server.ResponseStatusException.class);
        org.mockito.Mockito.verifyNoInteractions(fileCleanup, messageRepository, events);
    }

    @Test
    void conversationDeletedDuringInferenceCannotBeRecreatedOrSaveImage() {
        var conversation = new AiConversation(7L, "deleted", "제목", "답변", null);
        when(conversationRepository.findBySessionIdAndUserId("deleted", 7L)).thenReturn(Optional.of(conversation));
        when(aiChatClient.chatWithImage(any(), any())).thenReturn(new AiChatGatewayResponse("deleted", "답변", "guesthouse", 1, Map.of()));
        var image = new MockMultipartFile("image", "test.jpg", "image/jpeg", new byte[]{1});
        org.assertj.core.api.Assertions.assertThatThrownBy(() -> aiChatService.chatWithImage(7L, new AiChatRequest("사진", "deleted"), image))
                .isInstanceOf(org.springframework.web.server.ResponseStatusException.class);
        org.mockito.Mockito.verifyNoInteractions(imageService, messageRepository);
        org.mockito.Mockito.verify(conversationRepository, org.mockito.Mockito.never()).save(any());
    }

    @Test
    void busyImageRequestDoesNotSaveUploadOrConversation() {
        var image = new MockMultipartFile("image", "test.jpg", "image/jpeg", new byte[]{1});
        when(aiChatClient.chatWithImage(any(), any())).thenThrow(new AiBusyException());
        org.assertj.core.api.Assertions.assertThatThrownBy(() -> aiChatService.chatWithImage(
                7L, new AiChatRequest("이미지 질문", null), image)).isInstanceOf(AiBusyException.class);
        org.mockito.Mockito.verifyNoInteractions(imageService, messageRepository, conversationRepository);
    }

    @Mock
    private AiChatClient aiChatClient;

    @Mock
    private AiConversationRepository conversationRepository;

    @Mock
    private AiConversationMessageRepository messageRepository;

    @Mock
    private ImageService imageService;

    @Mock private guesthouse.user.service.WithdrawalFileCleanup fileCleanup;
    @Mock private org.springframework.context.ApplicationEventPublisher events;
    @Mock private org.springframework.transaction.support.TransactionTemplate transactions;

    private AiChatService aiChatService;

    @BeforeEach
    void setUp() {
        aiChatService = new AiChatService(
                aiChatClient,
                conversationRepository,
                messageRepository,
                new ObjectMapper(),
                imageService,
                fileCleanup,
                events,
                transactions
        );
        org.mockito.Mockito.lenient().when(transactions.execute(any())).thenAnswer(invocation ->
                ((org.springframework.transaction.support.TransactionCallback<?>) invocation.getArgument(0)).doInTransaction(
                        org.mockito.Mockito.mock(org.springframework.transaction.TransactionStatus.class)));
    }

    @Test
    void firstAuthenticatedQuestionCreatesConversationAndTwoMessages() {
        Map<String, Object> context = Map.of("activeDomain", "guesthouse");
        when(aiChatClient.chat(any())).thenReturn(new AiChatGatewayResponse(
                "new-session",
                "추천 답변",
                "guesthouse",
                0.98,
                context
        ));
        when(conversationRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

        AiChatResponse response = aiChatService.chat(
                7L,
                new AiChatRequest("애월 게스트하우스 추천해줘", null)
        );

        assertThat(response.sessionId()).isEqualTo("new-session");

        ArgumentCaptor<AiConversation> conversationCaptor = ArgumentCaptor.forClass(AiConversation.class);
        verify(conversationRepository).save(conversationCaptor.capture());
        assertThat(conversationCaptor.getValue().getUserId()).isEqualTo(7L);
        assertThat(conversationCaptor.getValue().getContextJson()).contains("guesthouse");

        @SuppressWarnings("unchecked")
        ArgumentCaptor<List<AiConversationMessage>> messagesCaptor = ArgumentCaptor.forClass(List.class);
        verify(messageRepository).saveAll(messagesCaptor.capture());
        assertThat(messagesCaptor.getValue()).extracting(AiConversationMessage::getRole)
                .containsExactly("user", "assistant");
    }

    @Test
    void savedConversationRestoresDurableContext() {
        AiConversation conversation = new AiConversation(
                7L,
                "saved-session",
                "이전 질문",
                "이전 답변",
                "{\"activeDomain\":\"staff_step\"}"
        );
        when(conversationRepository.findBySessionIdAndUserId("saved-session", 7L))
                .thenReturn(Optional.of(conversation));
        when(conversationRepository.findOwnedForUpdate("saved-session", 7L)).thenReturn(Optional.of(conversation));
        when(aiChatClient.chat(any())).thenReturn(new AiChatGatewayResponse(
                "saved-session",
                "후속 답변",
                "staff_step",
                0.9,
                Map.of("activeDomain", "staff_step")
        ));
        when(conversationRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

        aiChatService.chat(7L, new AiChatRequest("근무 기간은?", "saved-session"));

        ArgumentCaptor<AiChatGatewayRequest> requestCaptor = ArgumentCaptor.forClass(AiChatGatewayRequest.class);
        verify(aiChatClient).chat(requestCaptor.capture());
        assertThat(requestCaptor.getValue().sessionId()).isEqualTo("saved-session");
        assertThat(requestCaptor.getValue().context()).containsEntry("activeDomain", "staff_step");
        assertThat(requestCaptor.getValue().stateless()).isTrue();
    }

    @Test
    void unknownSessionIsNotForwardedForAuthenticatedUser() {
        when(conversationRepository.findBySessionIdAndUserId("someone-elses-session", 7L))
                .thenReturn(Optional.empty());
        when(aiChatClient.chat(any())).thenReturn(new AiChatGatewayResponse(
                "safe-new-session",
                "새 답변",
                "guesthouse",
                0.8,
                Map.of()
        ));
        when(conversationRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

        aiChatService.chat(7L, new AiChatRequest("질문", "someone-elses-session"));

        ArgumentCaptor<AiChatGatewayRequest> requestCaptor = ArgumentCaptor.forClass(AiChatGatewayRequest.class);
        verify(aiChatClient).chat(requestCaptor.capture());
        assertThat(requestCaptor.getValue().sessionId()).isNull();
        assertThat(requestCaptor.getValue().context()).isNull();
    }

    @Test
    void imageQuestionStoresImageUrlWithUserMessage() {
        MockMultipartFile image = new MockMultipartFile(
                "image",
                "jeju.jpg",
                "image/jpeg",
                new byte[]{1, 2, 3}
        );
        when(imageService.saveImage(image, 7L)).thenReturn("/images/application/jeju.jpg");
        when(aiChatClient.chatWithImage(any(), any())).thenReturn(new AiChatGatewayResponse(
                "image-session",
                "이미지 답변",
                "guesthouse",
                0.9,
                Map.of("activeDomain", "guesthouse")
        ));
        when(conversationRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

        aiChatService.chatWithImage(
                7L,
                new AiChatRequest("이런 분위기 게하 추천해줘", null),
                image
        );

        @SuppressWarnings("unchecked")
        ArgumentCaptor<List<AiConversationMessage>> messagesCaptor = ArgumentCaptor.forClass(List.class);
        verify(messageRepository).saveAll(messagesCaptor.capture());
        assertThat(messagesCaptor.getValue().getFirst().getImageUrl())
                .isEqualTo("/images/application/jeju.jpg");
    }
}
