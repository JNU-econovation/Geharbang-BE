# 백엔드 파일별 소스 안내

대상은 `src/main/java`의 운영 Java 소스다. 생성 코드(`build/`), 의존성 캐시, 비밀 환경변수 파일은 제외한다.

각 Java 파일의 주석은 역할을 짧게 설명한다. 인증·스냅샷·탈퇴처럼 주의할 동작은 별도로 적었다.
아래 목록은 파일을 찾기 위한 색인이다. 인자와 반환값은 Swagger를, 상태 변경 조건은 서비스 구현을 확인한다.

## 읽는 순서

패키지 내부 전용 타입인 [AiChatImageValidator](../src/main/java/guesthouse/ai/AiChatImageValidator.java)는
AI 첨부 이미지의 MIME·파일 시그니처 검증을 수행한다.

1. Controller에서 요청 경로와 `@UserId` 인증 조건을 확인한다.
2. 요청 DTO의 Bean Validation과 서비스 메서드의 소유권·상태 검사를 확인한다.
3. Repository·Entity에서 조회 및 저장 구조를 확인한다.
4. 외부 AI·OAuth·파일 삭제는 DB 트랜잭션 밖의 부작용도 함께 확인한다.

## AI

- [AiConversationFileCleanupListener](../src/main/java/guesthouse/ai/AiConversationFileCleanupListener.java) — 대화 삭제 커밋 후 첨부 파일 정리를 시도한다. 실패한 작업은 영구 큐가 재시도한다.

- [AiChatClient](../src/main/java/guesthouse/ai/AiChatClient.java) — 모듈 협력 타입; 주요 메서드: `chat`, `chatWithImage`, `health`, `reset`。
- [AiChatController](../src/main/java/guesthouse/ai/AiChatController.java) — HTTP 요청과 응답; 주요 메서드: `health`, `chat`, `chatWithImage`, `getConversations`, `getConversation`, `deleteConversation`, `reset`。
- [AiChatService](../src/main/java/guesthouse/ai/AiChatService.java) — 모듈 협력 타입; 주요 메서드: `chat`, `chatWithImage`, `getConversations`, `getConversation`, `deleteConversation`。
- [AiIndexDomain](../src/main/java/guesthouse/ai/AiIndexDomain.java) — 모듈 협력 타입; 주요 메서드: `path`。
- [AiIndexSyncAction](../src/main/java/guesthouse/ai/AiIndexSyncAction.java) — 모듈 협력 타입。
- [AiIndexSyncEvent](../src/main/java/guesthouse/ai/AiIndexSyncEvent.java) — 모듈 협력 타입。
- [AiIndexSyncListener](../src/main/java/guesthouse/ai/AiIndexSyncListener.java) — 모듈 협력 타입; 주요 메서드: `synchronize`。
- [AiConversation](../src/main/java/guesthouse/ai/domain/AiConversation.java) — 모듈 협력 타입; 주요 메서드: `updateAfterAnswer`。
- [AiConversationMessage](../src/main/java/guesthouse/ai/domain/AiConversationMessage.java) — 모듈 협력 타입; 주요 메서드: `user`, `assistant`。
- [AiChatGatewayRequest](../src/main/java/guesthouse/ai/dto/AiChatGatewayRequest.java) — 전달 데이터 계약。
- [AiChatGatewayResponse](../src/main/java/guesthouse/ai/dto/AiChatGatewayResponse.java) — 전달 데이터 계약; 주요 메서드: `toPublicResponse`。
- [AiChatRequest](../src/main/java/guesthouse/ai/dto/AiChatRequest.java) — 전달 데이터 계약。
- [AiChatResponse](../src/main/java/guesthouse/ai/dto/AiChatResponse.java) — 전달 데이터 계약。
- [AiConversationDetailResponse](../src/main/java/guesthouse/ai/dto/AiConversationDetailResponse.java) — 전달 데이터 계약。
- [AiConversationMessageResponse](../src/main/java/guesthouse/ai/dto/AiConversationMessageResponse.java) — 전달 데이터 계약; 주요 메서드: `from`。
- [AiConversationSummary](../src/main/java/guesthouse/ai/dto/AiConversationSummary.java) — 전달 데이터 계약; 주요 메서드: `from`。
- [AiConversationMessageRepository](../src/main/java/guesthouse/ai/repository/AiConversationMessageRepository.java) — 데이터 조회·저장 계약。
- [AiConversationRepository](../src/main/java/guesthouse/ai/repository/AiConversationRepository.java) — 데이터 조회·저장 계약。
## 지원 내역

- [ApplicationRecordController](../src/main/java/guesthouse/application_record/controller/ApplicationRecordController.java) — HTTP 요청과 응답; 주요 메서드: `getApplicationRecords`, `getApplicationRecord`, `getApplicationRecordQuestions`, `approveApplicationRecord`, `getMyApplicationRecords`。
- [ApplicationRecord](../src/main/java/guesthouse/application_record/domain/model/ApplicationRecord.java) — 영속 상태·매핑; 주요 메서드: `hasStaffRecruitmentSnapshot`, `approve`。
- [Status](../src/main/java/guesthouse/application_record/domain/vo/Status.java) — 도메인 값·상태; 주요 메서드: `isAccepted`。
- [ApplicationRecordDTO](../src/main/java/guesthouse/application_record/dto/ApplicationRecordDTO.java) — 전달 데이터 계약; 주요 메서드: `from`, `fromSnapshot`。
- [ApplicationRecordQuestionDto](../src/main/java/guesthouse/application_record/dto/response/ApplicationRecordQuestionDto.java) — 전달 데이터 계약。
- [ApplicationRecordQuestionsResponse](../src/main/java/guesthouse/application_record/dto/response/ApplicationRecordQuestionsResponse.java) — 전달 데이터 계약。
- [ApplicationRecordResponse](../src/main/java/guesthouse/application_record/dto/response/ApplicationRecordResponse.java) — 전달 데이터 계약; 주요 메서드: `of`。
- [MyApplicationRecordsResponse](../src/main/java/guesthouse/application_record/dto/response/MyApplicationRecordsResponse.java) — 전달 데이터 계약。
- [SubmittedApplicationDto](../src/main/java/guesthouse/application_record/dto/response/SubmittedApplicationDto.java) — 전달 데이터 계약; 주요 메서드: `of`。
- [SubmittedApplicationsResponse](../src/main/java/guesthouse/application_record/dto/response/SubmittedApplicationsResponse.java) — 전달 데이터 계약。
- [ApplicationRecordErrorCode](../src/main/java/guesthouse/application_record/exception/ApplicationRecordErrorCode.java) — 오류 코드·예외; 주요 메서드: `getMessage`, `getStatus`, `getErrorCode`。
- [ApplicationRecordException](../src/main/java/guesthouse/application_record/exception/ApplicationRecordException.java) — 오류 코드·예외。
- [ApplicationRecordRepository](../src/main/java/guesthouse/application_record/repository/ApplicationRecordRepository.java) — 데이터 조회·저장 계약。
- [ApplicationRecordService](../src/main/java/guesthouse/application_record/service/ApplicationRecordService.java) — 업무 처리; 주요 메서드: `apply`, `getApplicationRecords`, `getApplicationRecord`, `getApplicationRecordQuestions`, `approveApplicationRecord`, `getMyApplicationRecords`。
## 지원서

- [ApplicationController](../src/main/java/guesthouse/application/controller/ApplicationController.java) — HTTP 요청과 응답; 주요 메서드: `saveApplication`, `applyForStaffRecruitment`, `hasApplication`, `getMyApplication`。
- [ImageController](../src/main/java/guesthouse/application/controller/ImageController.java) — HTTP 요청과 응답; 주요 메서드: `saveApplicationImage`, `saveApplicationImages`。
- [Application](../src/main/java/guesthouse/application/domain/model/Application.java) — 영속 상태·매핑; 주요 메서드: `update`。
- [QuestionAnswer](../src/main/java/guesthouse/application/domain/model/QuestionAnswer.java) — 영속 상태·매핑。
- [DayOfWeek](../src/main/java/guesthouse/application/domain/vo/DayOfWeek.java) — 도메인 값·상태; 주요 메서드: `fromValue`。
- [Mbti](../src/main/java/guesthouse/application/domain/vo/Mbti.java) — 도메인 값·상태; 주요 메서드: `fromValue`。
- [Style](../src/main/java/guesthouse/application/domain/vo/Style.java) — 도메인 값·상태; 주요 메서드: `fromValue`。
- [ApplicationSnapShotDTO](../src/main/java/guesthouse/application/dto/ApplicationSnapShotDTO.java) — 전달 데이터 계약; 주요 메서드: `from`。
- [MyApplicationDTO](../src/main/java/guesthouse/application/dto/MyApplicationDTO.java) — 전달 데이터 계약; 주요 메서드: `from`。
- [QuestionAnswerDTO](../src/main/java/guesthouse/application/dto/QuestionAnswerDTO.java) — 전달 데이터 계약。
- [ApplicationApplyRequest](../src/main/java/guesthouse/application/dto/requset/ApplicationApplyRequest.java) — 전달 데이터 계약。
- [ApplicationSaveRequest](../src/main/java/guesthouse/application/dto/requset/ApplicationSaveRequest.java) — 전달 데이터 계약。
- [ApplicationExistenceResponse](../src/main/java/guesthouse/application/dto/response/ApplicationExistenceResponse.java) — 전달 데이터 계약。
- [ApplicationImageSaveResponse](../src/main/java/guesthouse/application/dto/response/ApplicationImageSaveResponse.java) — 전달 데이터 계약。
- [ApplicationSaveResponse](../src/main/java/guesthouse/application/dto/response/ApplicationSaveResponse.java) — 전달 데이터 계약。
- [ImagesSaveResponse](../src/main/java/guesthouse/application/dto/response/ImagesSaveResponse.java) — 전달 데이터 계약。
- [MyApplicationResponse](../src/main/java/guesthouse/application/dto/response/MyApplicationResponse.java) — 전달 데이터 계약; 주요 메서드: `from`。
- [ApplicationErrorCode](../src/main/java/guesthouse/application/exception/ApplicationErrorCode.java) — 오류 코드·예외; 주요 메서드: `getMessage`, `getStatus`, `getErrorCode`。
- [ApplicationException](../src/main/java/guesthouse/application/exception/ApplicationException.java) — 오류 코드·예외。
- [DayOfWeekNotMatchedException](../src/main/java/guesthouse/application/exception/DayOfWeekNotMatchedException.java) — 오류 코드·예외。
- [ImageException](../src/main/java/guesthouse/application/exception/ImageException.java) — 오류 코드·예외。
- [MbtiNotMatchedException](../src/main/java/guesthouse/application/exception/MbtiNotMatchedException.java) — 오류 코드·예외。
- [SnapShotException](../src/main/java/guesthouse/application/exception/SnapShotException.java) — 오류 코드·예외。
- [StyleNotMatchedException](../src/main/java/guesthouse/application/exception/StyleNotMatchedException.java) — 오류 코드·예외。
- [ApplicationMapper](../src/main/java/guesthouse/application/mapper/ApplicationMapper.java) — 모듈 협력 타입; 주요 메서드: `toEntity`, `toDayOfWeekSet`, `toStyleSet`。
- [ApplicationRepository](../src/main/java/guesthouse/application/repository/ApplicationRepository.java) — 데이터 조회·저장 계약。
- [QuestionAnswerRepository](../src/main/java/guesthouse/application/repository/QuestionAnswerRepository.java) — 데이터 조회·저장 계약。
- [ApplicationService](../src/main/java/guesthouse/application/service/ApplicationService.java) — 업무 처리; 주요 메서드: `save`, `getApplication`, `hasApplication`, `getMyApplication`。
- [ImageService](../src/main/java/guesthouse/application/service/ImageService.java) — 업무 처리; 주요 메서드: `saveImage`, `saveImages`。
## 사장님 인증

- [CertificateController](../src/main/java/guesthouse/certificate/controller/CertificateController.java) — HTTP 요청과 응답; 주요 메서드: `submitCertificate`, `uploadFile`, `decideCertificate`, `getCertificateList`, `getDetails`。
- [FileUploadedResponse](../src/main/java/guesthouse/certificate/controller/FileUploadedResponse.java) — 모듈 협력 타입。
- [Certificate](../src/main/java/guesthouse/certificate/domain/model/Certificate.java) — 영속 상태·매핑; 주요 메서드: `getFileName`, `decide`。
- [CertificateType](../src/main/java/guesthouse/certificate/domain/vo/CertificateType.java) — 도메인 값·상태。
- [Status](../src/main/java/guesthouse/certificate/domain/vo/Status.java) — 도메인 값·상태; 주요 메서드: `isInReview`。
- [CertificateDTO](../src/main/java/guesthouse/certificate/dto/CertificateDTO.java) — 전달 데이터 계약; 주요 메서드: `from`。
- [CertificateDecisionRequest](../src/main/java/guesthouse/certificate/dto/request/CertificateDecisionRequest.java) — 전달 데이터 계약。
- [CertificateDetailsResponse](../src/main/java/guesthouse/certificate/dto/request/CertificateDetailsResponse.java) — 전달 데이터 계약; 주요 메서드: `from`。
- [SubmitCertificateRequest](../src/main/java/guesthouse/certificate/dto/request/SubmitCertificateRequest.java) — 전달 데이터 계약。
- [CertificateDetailsDTO](../src/main/java/guesthouse/certificate/dto/response/CertificateDetailsDTO.java) — 전달 데이터 계약; 주요 메서드: `from`。
- [SubmittedCertificatesResponse](../src/main/java/guesthouse/certificate/dto/response/SubmittedCertificatesResponse.java) — 전달 데이터 계약。
- [CertificateErrorCode](../src/main/java/guesthouse/certificate/exception/CertificateErrorCode.java) — 오류 코드·예외; 주요 메서드: `getMessage`, `getStatus`, `getErrorCode`。
- [CertificateException](../src/main/java/guesthouse/certificate/exception/CertificateException.java) — 오류 코드·예외。
- [CertificateRepository](../src/main/java/guesthouse/certificate/repository/CertificateRepository.java) — 데이터 조회·저장 계약。
- [CertificateService](../src/main/java/guesthouse/certificate/service/CertificateService.java) — 업무 처리; 주요 메서드: `submitCertificate`, `uploadFile`, `decide`, `getSubmittedCertificates`, `getDetails`。
## 채팅

- [ChatMessageController](../src/main/java/guesthouse/chat/controller/ChatMessageController.java) — HTTP 요청과 응답; 주요 메서드: `getMessages`, `sendMessage`。
- [ChatRoomController](../src/main/java/guesthouse/chat/controller/ChatRoomController.java) — HTTP 요청과 응답; 주요 메서드: `createRoom`, `getRooms`, `markAsRead`。
- [ChatMessage](../src/main/java/guesthouse/chat/domain/model/ChatMessage.java) — 영속 상태·매핑; 주요 메서드: `markAsRead`。
- [ChatRoom](../src/main/java/guesthouse/chat/domain/model/ChatRoom.java) — 영속 상태·매핑; 주요 메서드: `isParticipant`, `getOpponentId`, `getParticipantIds`, `updateLastMessage`。
- [ChatMessageSendRequest](../src/main/java/guesthouse/chat/dto/request/ChatMessageSendRequest.java) — 전달 데이터 계약。
- [ChatRoomCreateRequest](../src/main/java/guesthouse/chat/dto/request/ChatRoomCreateRequest.java) — 전달 데이터 계약。
- [ChatMessageDto](../src/main/java/guesthouse/chat/dto/response/ChatMessageDto.java) — 전달 데이터 계약; 주요 메서드: `from`。
- [ChatMessagesResponse](../src/main/java/guesthouse/chat/dto/response/ChatMessagesResponse.java) — 전달 데이터 계약。
- [ChatRoomCreateResponse](../src/main/java/guesthouse/chat/dto/response/ChatRoomCreateResponse.java) — 전달 데이터 계약。
- [ChatRoomDto](../src/main/java/guesthouse/chat/dto/response/ChatRoomDto.java) — 전달 데이터 계약; 주요 메서드: `of`。
- [ChatRoomsResponse](../src/main/java/guesthouse/chat/dto/response/ChatRoomsResponse.java) — 전달 데이터 계약。
- [ChatErrorCode](../src/main/java/guesthouse/chat/exception/ChatErrorCode.java) — 오류 코드·예외; 주요 메서드: `getMessage`, `getStatus`, `getErrorCode`。
- [ChatException](../src/main/java/guesthouse/chat/exception/ChatException.java) — 오류 코드·예외。
- [ChatMessageRepository](../src/main/java/guesthouse/chat/repository/ChatMessageRepository.java) — 데이터 조회·저장 계약。
- [ChatRoomRepository](../src/main/java/guesthouse/chat/repository/ChatRoomRepository.java) — 데이터 조회·저장 계약。
- [ChatService](../src/main/java/guesthouse/chat/service/ChatService.java) — 업무 처리; 주요 메서드: `createRoom`, `getRooms`, `getMessages`, `sendMessage`, `markAsRead`。
- [ChatWebSocketHandler](../src/main/java/guesthouse/chat/websocket/ChatWebSocketHandler.java) — 모듈 협력 타입; 주요 메서드: `afterConnectionEstablished`, `afterConnectionClosed`。
- [ChatWebSocketSessionRegistry](../src/main/java/guesthouse/chat/websocket/ChatWebSocketSessionRegistry.java) — 모듈 협력 타입; 주요 메서드: `add`, `remove`, `addRoomPresence`, `removeRoomPresence`, `isInRoom`, `broadcast`。
## 공통

- [UserIdResolver](../src/main/java/guesthouse/common/annotation/resolver/UserIdResolver.java) — 모듈 협력 타입; 주요 메서드: `supportsParameter`, `resolveArgument`。
- [UserId](../src/main/java/guesthouse/common/annotation/UserId.java) — 모듈 협력 타입。
- [ValidPhoneNumberPatternValidator](../src/main/java/guesthouse/common/annotation/validator/ValidPhoneNumberPatternValidator.java) — 모듈 협력 타입; 주요 메서드: `isValid`。
- [ValidPhoneNumberPattern](../src/main/java/guesthouse/common/annotation/ValidPhoneNumberPattern.java) — 모듈 협력 타입。
- [ApiDocumentationConfig](../src/main/java/guesthouse/common/config/ApiDocumentationConfig.java) — 모듈 협력 타입; 주요 메서드: `authenticationDocumentation`, `schemaExamples`。
- [OpenApiConfig](../src/main/java/guesthouse/common/config/OpenApiConfig.java) — 모듈 협력 타입; 주요 메서드: `openAPI`。
- [QuerydslConfig](../src/main/java/guesthouse/common/config/QuerydslConfig.java) — 모듈 협력 타입; 주요 메서드: `jpaQueryFactory`。
- [UserIdParameterCustomizer](../src/main/java/guesthouse/common/config/UserIdParameterCustomizer.java) — 모듈 협력 타입; 주요 메서드: `customize`。
- [WebConfig](../src/main/java/guesthouse/common/config/WebConfig.java) — 모듈 협력 타입; 주요 메서드: `addArgumentResolvers`。
- [WebSocketConfig](../src/main/java/guesthouse/common/config/WebSocketConfig.java) — 모듈 협력 타입; 주요 메서드: `registerWebSocketHandlers`。
- [TimeEntity](../src/main/java/guesthouse/common/domain/TimeEntity.java) — 모듈 협력 타입。
- [ErrorCode](../src/main/java/guesthouse/common/exception/ErrorCode.java) — 오류 코드·예외。
- [ErrorResponse](../src/main/java/guesthouse/common/exception/ErrorResponse.java) — 오류 코드·예외。
- [GlobalExceptionHandler](../src/main/java/guesthouse/common/exception/GlobalExceptionHandler.java) — 오류 코드·예외; 주요 메서드: `handle`, `handleBadRequest`。
- [GuestHouseException](../src/main/java/guesthouse/common/exception/GuestHouseException.java) — 오류 코드·예외; 주요 메서드: `getErrorCode`。
- [ValidationMessage](../src/main/java/guesthouse/common/exception/message/ValidationMessage.java) — 오류 코드·예외。
## GuestHouseApplication.java

- [GuestHouseApplication](../src/main/java/guesthouse/GuestHouseApplication.java) — 모듈 협력 타입; 주요 메서드: `main`。
## 게스트하우스

- [GuestHousePostController](../src/main/java/guesthouse/guestHousePost/controller/GuestHousePostController.java) — HTTP 요청과 응답; 주요 메서드: `getAiData`, `getAiDataItem`, `getPosts`, `random`, `getGuestHouseMapPosts`, `createGuestHousePost`, `getGuestHousePostDetails`, `getOwnGuestHousePosts`。
- [Amenity](../src/main/java/guesthouse/guestHousePost/domain/model/Amenity.java) — 영속 상태·매핑。
- [GuestHousePost](../src/main/java/guesthouse/guestHousePost/domain/model/GuestHousePost.java) — 영속 상태·매핑; 주요 메서드: `changeStatus`, `update`。
- [GuestHousePostImage](../src/main/java/guesthouse/guestHousePost/domain/model/GuestHousePostImage.java) — 영속 상태·매핑。
- [Party](../src/main/java/guesthouse/guestHousePost/domain/model/Party.java) — 영속 상태·매핑。
- [PartyImage](../src/main/java/guesthouse/guestHousePost/domain/model/PartyImage.java) — 영속 상태·매핑。
- [Room](../src/main/java/guesthouse/guestHousePost/domain/model/Room.java) — 영속 상태·매핑。
- [RoomImage](../src/main/java/guesthouse/guestHousePost/domain/model/RoomImage.java) — 영속 상태·매핑。
- [Contact](../src/main/java/guesthouse/guestHousePost/domain/vo/Contact.java) — 도메인 값·상태; 주요 메서드: `getReservationUrl`。
- [DayOfWeek](../src/main/java/guesthouse/guestHousePost/domain/vo/DayOfWeek.java) — 도메인 값·상태。
- [GuestHouseFilter](../src/main/java/guesthouse/guestHousePost/domain/vo/GuestHouseFilter.java) — 도메인 값·상태。
- [ImageType](../src/main/java/guesthouse/guestHousePost/domain/vo/ImageType.java) — 도메인 값·상태。
- [Mood](../src/main/java/guesthouse/guestHousePost/domain/vo/Mood.java) — 도메인 값·상태。
- [PartyType](../src/main/java/guesthouse/guestHousePost/domain/vo/PartyType.java) — 도메인 값·상태。
- [RoomHeadCount](../src/main/java/guesthouse/guestHousePost/domain/vo/RoomHeadCount.java) — 도메인 값·상태。
- [RoomType](../src/main/java/guesthouse/guestHousePost/domain/vo/RoomType.java) — 도메인 값·상태。
- [Status](../src/main/java/guesthouse/guestHousePost/domain/vo/Status.java) — 도메인 값·상태; 주요 메서드: `isClosed`。
- [GuestHousePostDetailsDTO](../src/main/java/guesthouse/guestHousePost/dto/GuestHousePostDetailsDTO.java) — 전달 데이터 계약; 주요 메서드: `from`。
- [GuestHousePostDto](../src/main/java/guesthouse/guestHousePost/dto/GuestHousePostDto.java) — 전달 데이터 계약; 주요 메서드: `of`。
- [GuestHousePostsResponse](../src/main/java/guesthouse/guestHousePost/dto/GuestHousePostsResponse.java) — 전달 데이터 계약。
- [PartyWithImageUrlDTO](../src/main/java/guesthouse/guestHousePost/dto/PartyWithImageUrlDTO.java) — 전달 데이터 계약; 주요 메서드: `from`。
- [RandomGuestHousePostDto](../src/main/java/guesthouse/guestHousePost/dto/RandomGuestHousePostDto.java) — 전달 데이터 계약; 주요 메서드: `of`。
- [RandomGuestHousePostsResponse](../src/main/java/guesthouse/guestHousePost/dto/RandomGuestHousePostsResponse.java) — 전달 데이터 계약。
- [ChangeStatusRequest](../src/main/java/guesthouse/guestHousePost/dto/request/ChangeStatusRequest.java) — 전달 데이터 계약。
- [GuestHouseCreateRequest](../src/main/java/guesthouse/guestHousePost/dto/request/GuestHouseCreateRequest.java) — 전달 데이터 계약; 주요 메서드: `Location`, `Party`, `Room`, `Contact`。
- [GuestHouseAiDataResponse](../src/main/java/guesthouse/guestHousePost/dto/response/GuestHouseAiDataResponse.java) — 전달 데이터 계약; 주요 메서드: `Item`。
- [GuestHouseCreateResponse](../src/main/java/guesthouse/guestHousePost/dto/response/GuestHouseCreateResponse.java) — 전달 데이터 계약。
- [GuestHouseMapPostDto](../src/main/java/guesthouse/guestHousePost/dto/response/GuestHouseMapPostDto.java) — 전달 데이터 계약; 주요 메서드: `of`。
- [GuestHousePostDetailsResponse](../src/main/java/guesthouse/guestHousePost/dto/response/GuestHousePostDetailsResponse.java) — 전달 데이터 계약; 주요 메서드: `from`。
- [OwnerGuestHousePostDto](../src/main/java/guesthouse/guestHousePost/dto/response/OwnerGuestHousePostDto.java) — 전달 데이터 계약; 주요 메서드: `of`。
- [OwnerGuestHousePostsResponse](../src/main/java/guesthouse/guestHousePost/dto/response/OwnerGuestHousePostsResponse.java) — 전달 데이터 계약。
- [RoomWithImageUrlDTO](../src/main/java/guesthouse/guestHousePost/dto/RoomWithImageUrlDTO.java) — 전달 데이터 계약; 주요 메서드: `from`。
- [GuestHousePostErrorCode](../src/main/java/guesthouse/guestHousePost/exception/GuestHousePostErrorCode.java) — 오류 코드·예외; 주요 메서드: `getMessage`, `getStatus`, `getErrorCode`。
- [GuestHousePostException](../src/main/java/guesthouse/guestHousePost/exception/GuestHousePostException.java) — 오류 코드·예외。
- [AmenityRepository](../src/main/java/guesthouse/guestHousePost/repository/AmenityRepository.java) — 데이터 조회·저장 계약。
- [GuestHousePostCustomRepository](../src/main/java/guesthouse/guestHousePost/repository/GuestHousePostCustomRepository.java) — 데이터 조회·저장 계약。
- [GuestHousePostImageRepository](../src/main/java/guesthouse/guestHousePost/repository/GuestHousePostImageRepository.java) — 데이터 조회·저장 계약。
- [GuestHousePostRepository](../src/main/java/guesthouse/guestHousePost/repository/GuestHousePostRepository.java) — 데이터 조회·저장 계약。
- [GuestHousePostRepositoryImpl](../src/main/java/guesthouse/guestHousePost/repository/GuestHousePostRepositoryImpl.java) — 데이터 조회·저장 계약; 주요 메서드: `searchByFilter`, `findRandom`。
- [PartyImageRepository](../src/main/java/guesthouse/guestHousePost/repository/PartyImageRepository.java) — 데이터 조회·저장 계약。
- [PartyRepository](../src/main/java/guesthouse/guestHousePost/repository/PartyRepository.java) — 데이터 조회·저장 계약。
- [RoomImageRepository](../src/main/java/guesthouse/guestHousePost/repository/RoomImageRepository.java) — 데이터 조회·저장 계약。
- [RoomRepository](../src/main/java/guesthouse/guestHousePost/repository/RoomRepository.java) — 데이터 조회·저장 계약。
- [AmenityMapper](../src/main/java/guesthouse/guestHousePost/service/AmenityMapper.java) — 업무 처리; 주요 메서드: `toAmenities`。
- [GuestHouseMapper](../src/main/java/guesthouse/guestHousePost/service/GuestHouseMapper.java) — 업무 처리; 주요 메서드: `toPost`, `createPoint`, `createContact`。
- [GuestHousePostService](../src/main/java/guesthouse/guestHousePost/service/GuestHousePostService.java) — 업무 처리; 주요 메서드: `getGuestHousePosts`, `getGuestHouseMapPosts`, `getActiveGuestHousesForAi`, `getActiveGuestHouseForAi`, `getRandomGuestHousePosts`, `create`, `updateGuestHousePost`, `getDetails`。
- [ImageMapper](../src/main/java/guesthouse/guestHousePost/service/ImageMapper.java) — 업무 처리; 주요 메서드: `toGuestHousePostImages`, `toPartyImage`, `toRoomImage`。
- [PartyMapper](../src/main/java/guesthouse/guestHousePost/service/PartyMapper.java) — 업무 처리; 주요 메서드: `toParty`。
- [RoomMapper](../src/main/java/guesthouse/guestHousePost/service/RoomMapper.java) — 업무 처리; 주요 메서드: `toRoom`。
## 지도

- [NaverMapController](../src/main/java/guesthouse/map/controller/NaverMapController.java) — HTTP 요청과 응답; 주요 메서드: `localSearch`, `geocode`, `reverseGeocode`。
- [NaverAddressResponse](../src/main/java/guesthouse/map/dto/NaverAddressResponse.java) — 전달 데이터 계약。
- [NaverReverseGeocodeResponse](../src/main/java/guesthouse/map/dto/NaverReverseGeocodeResponse.java) — 전달 데이터 계약。
- [NaverMapErrorCode](../src/main/java/guesthouse/map/exception/NaverMapErrorCode.java) — 오류 코드·예외; 주요 메서드: `getMessage`, `getStatus`, `getErrorCode`。
- [NaverMapException](../src/main/java/guesthouse/map/exception/NaverMapException.java) — 오류 코드·예외。
- [NaverMapService](../src/main/java/guesthouse/map/service/NaverMapService.java) — 업무 처리; 주요 메서드: `localSearch`, `geocode`, `reverseGeocode`。
## 알림

- [NotificationController](../src/main/java/guesthouse/notification/controller/NotificationController.java) — HTTP 요청과 응답; 주요 메서드: `getNotifications`, `getUnreadCount`, `markAsRead`, `markAllAsRead`。
- [NotificationSettingController](../src/main/java/guesthouse/notification/controller/NotificationSettingController.java) — HTTP 요청과 응답; 주요 메서드: `getSetting`, `updateSetting`。
- [PushTokenController](../src/main/java/guesthouse/notification/controller/PushTokenController.java) — HTTP 요청과 응답; 주요 메서드: `register`, `unregister`。
- [Notification](../src/main/java/guesthouse/notification/domain/model/Notification.java) — 영속 상태·매핑; 주요 메서드: `markAsRead`。
- [NotificationSetting](../src/main/java/guesthouse/notification/domain/model/NotificationSetting.java) — 영속 상태·매핑; 주요 메서드: `update`。
- [PushToken](../src/main/java/guesthouse/notification/domain/model/PushToken.java) — 영속 상태·매핑; 주요 메서드: `activate`, `deactivate`。
- [NotificationTargetType](../src/main/java/guesthouse/notification/domain/vo/NotificationTargetType.java) — 도메인 값·상태。
- [NotificationType](../src/main/java/guesthouse/notification/domain/vo/NotificationType.java) — 도메인 값·상태。
- [ExpoPushMessageRequest](../src/main/java/guesthouse/notification/dto/request/ExpoPushMessageRequest.java) — 전달 데이터 계약; 주요 메서드: `of`。
- [NotificationSettingUpdateRequest](../src/main/java/guesthouse/notification/dto/request/NotificationSettingUpdateRequest.java) — 전달 데이터 계약。
- [PushTokenRegisterRequest](../src/main/java/guesthouse/notification/dto/request/PushTokenRegisterRequest.java) — 전달 데이터 계약。
- [ExpoPushResponse](../src/main/java/guesthouse/notification/dto/response/ExpoPushResponse.java) — 전달 데이터 계약。
- [ExpoPushTicket](../src/main/java/guesthouse/notification/dto/response/ExpoPushTicket.java) — 전달 데이터 계약; 주요 메서드: `isDeviceNotRegistered`。
- [NotificationDto](../src/main/java/guesthouse/notification/dto/response/NotificationDto.java) — 전달 데이터 계약; 주요 메서드: `from`。
- [NotificationSettingResponse](../src/main/java/guesthouse/notification/dto/response/NotificationSettingResponse.java) — 전달 데이터 계약; 주요 메서드: `from`。
- [NotificationsResponse](../src/main/java/guesthouse/notification/dto/response/NotificationsResponse.java) — 전달 데이터 계약。
- [UnreadNotificationCountResponse](../src/main/java/guesthouse/notification/dto/response/UnreadNotificationCountResponse.java) — 전달 데이터 계약。
- [NotificationErrorCode](../src/main/java/guesthouse/notification/exception/NotificationErrorCode.java) — 오류 코드·예외; 주요 메서드: `getMessage`, `getStatus`, `getErrorCode`。
- [NotificationException](../src/main/java/guesthouse/notification/exception/NotificationException.java) — 오류 코드·예외。
- [NotificationRepository](../src/main/java/guesthouse/notification/repository/NotificationRepository.java) — 데이터 조회·저장 계약。
- [NotificationSettingRepository](../src/main/java/guesthouse/notification/repository/NotificationSettingRepository.java) — 데이터 조회·저장 계약。
- [PushTokenRepository](../src/main/java/guesthouse/notification/repository/PushTokenRepository.java) — 데이터 조회·저장 계약。
- [ExpoPushService](../src/main/java/guesthouse/notification/service/ExpoPushService.java) — 업무 처리; 주요 메서드: `send`。
- [NotificationService](../src/main/java/guesthouse/notification/service/NotificationService.java) — 업무 처리; 주요 메서드: `getNotifications`, `getUnreadCount`, `markAsRead`, `markAllAsRead`, `createCertificateDecisionNotification`, `createStaffApplicationCreatedNotification`, `createApplicationAcceptedNotification`, `createChatMessageNotification`。
- [NotificationSettingService](../src/main/java/guesthouse/notification/service/NotificationSettingService.java) — 업무 처리; 주요 메서드: `getOrCreate`, `getSetting`, `updateSetting`。
- [PushTokenService](../src/main/java/guesthouse/notification/service/PushTokenService.java) — 업무 처리; 주요 메서드: `register`, `unregister`。
## 인증

- [Oauth2Controller](../src/main/java/guesthouse/oauth2/controller/Oauth2Controller.java) — HTTP 요청과 응답; 주요 메서드: `getKakaoLoginUri`, `login`, `getGoogleLoginUri`, `loginWithGoogle`, `loginWithApple`。
- [Oauth2Account](../src/main/java/guesthouse/oauth2/domain/model/Oauth2Account.java) — 영속 상태·매핑; 주요 메서드: `updateAppleRefreshToken`。
- [Provider](../src/main/java/guesthouse/oauth2/domain/vo/Provider.java) — 도메인 값·상태。
- [AppleLoginRequest](../src/main/java/guesthouse/oauth2/dto/request/AppleLoginRequest.java) — 전달 데이터 계약。
- [GoogleLoginUriResponse](../src/main/java/guesthouse/oauth2/dto/response/GoogleLoginUriResponse.java) — 전달 데이터 계약。
- [KaKaoLoginUriResponse](../src/main/java/guesthouse/oauth2/dto/response/KaKaoLoginUriResponse.java) — 전달 데이터 계약。
- [OauthLoginResponse](../src/main/java/guesthouse/oauth2/dto/response/OauthLoginResponse.java) — 전달 데이터 계약; 주요 메서드: `from`, `UserInfo`。
- [AuthenticationException](../src/main/java/guesthouse/oauth2/exception/AuthenticationException.java) — 오류 코드·예외。
- [AuthErrorCode](../src/main/java/guesthouse/oauth2/exception/AuthErrorCode.java) — 오류 코드·예외; 주요 메서드: `getMessage`, `getStatus`, `getErrorCode`。
- [Oauth2AccountRepository](../src/main/java/guesthouse/oauth2/repository/Oauth2AccountRepository.java) — 데이터 조회·저장 계약。
- [AppleClientSecretProvider](../src/main/java/guesthouse/oauth2/service/AppleClientSecretProvider.java) — 업무 처리; 주요 메서드: `create`。
- [AppleOAuth2Service](../src/main/java/guesthouse/oauth2/service/AppleOAuth2Service.java) — 업무 처리; 주요 메서드: `revoke`, `verifyAndGetSubject`, `exchangeAuthorizationCode`。
- [AppleTokenCipher](../src/main/java/guesthouse/oauth2/service/AppleTokenCipher.java) — 업무 처리; 주요 메서드: `encrypt`, `decrypt`。
- [AuthService](../src/main/java/guesthouse/oauth2/service/AuthService.java) — 업무 처리; 주요 메서드: `loginWithApple`, `loginWithProvider`。
- [AppleTokenResponse](../src/main/java/guesthouse/oauth2/service/dto/AppleTokenResponse.java) — 전달 데이터 계약。
- [GoogleTokenResponse](../src/main/java/guesthouse/oauth2/service/dto/GoogleTokenResponse.java) — 전달 데이터 계약。
- [GoogleUserInfo](../src/main/java/guesthouse/oauth2/service/dto/GoogleUserInfo.java) — 전달 데이터 계약。
- [KakaoTokenResponse](../src/main/java/guesthouse/oauth2/service/dto/KakaoTokenResponse.java) — 전달 데이터 계약。
- [KaKaoUserInfoResponse](../src/main/java/guesthouse/oauth2/service/dto/KaKaoUserInfoResponse.java) — 전달 데이터 계약。
- [LoginInfo](../src/main/java/guesthouse/oauth2/service/dto/LoginInfo.java) — 전달 데이터 계약。
- [GoogleOAuth2Service](../src/main/java/guesthouse/oauth2/service/GoogleOAuth2Service.java) — 업무 처리; 주요 메서드: `getLoginUri`, `getToken`, `getUserInfo`。
- [KaKaoOAuth2Service](../src/main/java/guesthouse/oauth2/service/KaKaoOAuth2Service.java) — 업무 처리; 주요 메서드: `getLoginUri`, `getToken`, `getUserInfo`。
- [TokenProcessor](../src/main/java/guesthouse/oauth2/service/TokenProcessor.java) — 업무 처리; 주요 메서드: `generateAccessToken`, `generateRefreshToken`, `parseAccessToken`, `parseRefreshToken`。
## 리뷰

- [ReviewAnalysisController](../src/main/java/guesthouse/review/analysis/controller/ReviewAnalysisController.java) — HTTP 요청과 응답; 주요 메서드: `getGuestHouseReviewInsights`, `getGuestHouseReviewReport`。
- [ReviewAnalysisCache](../src/main/java/guesthouse/review/analysis/domain/ReviewAnalysisCache.java) — 모듈 협력 타입; 주요 메서드: `update`。
- [ReviewAnalysisDtos](../src/main/java/guesthouse/review/analysis/dto/ReviewAnalysisDtos.java) — 전달 데이터 계약; 주요 메서드: `ReviewAiReviewRequest`, `ReviewAiCategorizeRequest`, `ReviewAiReportRequest`, `ReviewAiKeywordResponse`, `ReviewAiReportResponse`, `ReviewCategoryGroupResponse`, `ReviewKeywordGroupResponse`, `ReviewInsightsResponse`。
- [GuestHouseReviewAnalysisListener](../src/main/java/guesthouse/review/analysis/event/GuestHouseReviewAnalysisListener.java) — 모듈 협력 타입; 주요 메서드: `refresh`。
- [GuestHouseReviewChangedEvent](../src/main/java/guesthouse/review/analysis/event/GuestHouseReviewChangedEvent.java) — 모듈 협력 타입。
- [ReviewAnalysisCacheRepository](../src/main/java/guesthouse/review/analysis/repository/ReviewAnalysisCacheRepository.java) — 데이터 조회·저장 계약。
- [ReviewAnalysisClient](../src/main/java/guesthouse/review/analysis/service/ReviewAnalysisClient.java) — 업무 처리; 주요 메서드: `categorize`, `categorizeStrict`, `keywords`, `keywordsStrict`, `report`, `reportStrict`。
- [ReviewAnalysisService](../src/main/java/guesthouse/review/analysis/service/ReviewAnalysisService.java) — 업무 처리; 주요 메서드: `getGuestHouseReviewInsights`, `getGuestHouseReviewReport`, `refreshGuestHouseReviewAnalysis`。
- [ReviewController](../src/main/java/guesthouse/review/controller/ReviewController.java) — HTTP 요청과 응답; 주요 메서드: `create`, `createStaffRecruitmentReview`, `getReviews`, `getStaffRecruitmentReviews`, `getSummary`, `getStaffRecruitmentSummary`, `update`, `delete`。
- [Review](../src/main/java/guesthouse/review/domain/model/Review.java) — 영속 상태·매핑; 주요 메서드: `staffRecruitment`, `update`, `delete`。
- [ReviewImage](../src/main/java/guesthouse/review/domain/model/ReviewImage.java) — 영속 상태·매핑。
- [ReviewStatus](../src/main/java/guesthouse/review/domain/vo/ReviewStatus.java) — 도메인 값·상태。
- [ReviewTargetType](../src/main/java/guesthouse/review/domain/vo/ReviewTargetType.java) — 도메인 값·상태。
- [ReviewSaveRequest](../src/main/java/guesthouse/review/dto/request/ReviewSaveRequest.java) — 전달 데이터 계약。
- [ReviewResponse](../src/main/java/guesthouse/review/dto/response/ReviewResponse.java) — 전달 데이터 계약; 주요 메서드: `from`。
- [ReviewSaveResponse](../src/main/java/guesthouse/review/dto/response/ReviewSaveResponse.java) — 전달 데이터 계약。
- [ReviewsResponse](../src/main/java/guesthouse/review/dto/response/ReviewsResponse.java) — 전달 데이터 계약。
- [ReviewSummaryResponse](../src/main/java/guesthouse/review/dto/response/ReviewSummaryResponse.java) — 전달 데이터 계약。
- [ReviewErrorCode](../src/main/java/guesthouse/review/exception/ReviewErrorCode.java) — 오류 코드·예외; 주요 메서드: `getMessage`, `getStatus`, `getErrorCode`。
- [ReviewException](../src/main/java/guesthouse/review/exception/ReviewException.java) — 오류 코드·예외。
- [ReviewImageRepository](../src/main/java/guesthouse/review/repository/ReviewImageRepository.java) — 데이터 조회·저장 계약。
- [ReviewRepository](../src/main/java/guesthouse/review/repository/ReviewRepository.java) — 데이터 조회·저장 계약。
- [ReviewService](../src/main/java/guesthouse/review/service/ReviewService.java) — 업무 처리; 주요 메서드: `create`, `createStaffRecruitmentReview`, `getReviews`, `getStaffRecruitmentReviews`, `getSummary`, `getStaffRecruitmentSummary`, `createSummary`, `createSummaries`。
## 스텝 공고

- [StaffRecruitmentController](../src/main/java/guesthouse/staffrecruitment/controller/StaffRecruitmentController.java) — HTTP 요청과 응답; 주요 메서드: `getAiData`, `getAiDataItem`, `getDetails`, `getQuestions`, `getRecruitments`, `random`, `getStaffRecruitmentMapPosts`, `createStaffRecruitment`。
- [Contact](../src/main/java/guesthouse/staffrecruitment/domain/model/Contact.java) — 영속 상태·매핑。
- [Feature](../src/main/java/guesthouse/staffrecruitment/domain/model/Feature.java) — 영속 상태·매핑。
- [StaffRecruitment](../src/main/java/guesthouse/staffrecruitment/domain/model/StaffRecruitment.java) — 영속 상태·매핑; 주요 메서드: `plusViewCount`, `changeStatus`, `update`。
- [StaffRecruitmentImage](../src/main/java/guesthouse/staffrecruitment/domain/model/StaffRecruitmentImage.java) — 영속 상태·매핑。
- [StaffRecruitmentJob](../src/main/java/guesthouse/staffrecruitment/domain/model/StaffRecruitmentJob.java) — 영속 상태·매핑。
- [StaffRecruitmentQuestion](../src/main/java/guesthouse/staffrecruitment/domain/model/StaffRecruitmentQuestion.java) — 영속 상태·매핑。
- [Gender](../src/main/java/guesthouse/staffrecruitment/domain/vo/Gender.java) — 도메인 값·상태。
- [Region](../src/main/java/guesthouse/staffrecruitment/domain/vo/Region.java) — 도메인 값·상태。
- [SortType](../src/main/java/guesthouse/staffrecruitment/domain/vo/SortType.java) — 도메인 값·상태。
- [StaffRecruitmentFilter](../src/main/java/guesthouse/staffrecruitment/domain/vo/StaffRecruitmentFilter.java) — 도메인 값·상태。
- [StaffRecruitmentImageType](../src/main/java/guesthouse/staffrecruitment/domain/vo/StaffRecruitmentImageType.java) — 도메인 값·상태。
- [Status](../src/main/java/guesthouse/staffrecruitment/domain/vo/Status.java) — 도메인 값·상태; 주요 메서드: `isClosed`。
- [WorkingPeriod](../src/main/java/guesthouse/staffrecruitment/domain/vo/WorkingPeriod.java) — 도메인 값·상태。
- [WorkScheduleType](../src/main/java/guesthouse/staffrecruitment/domain/vo/WorkScheduleType.java) — 도메인 값·상태。
- [WorkType](../src/main/java/guesthouse/staffrecruitment/domain/vo/WorkType.java) — 도메인 값·상태。
- [ChangeStatusRequest](../src/main/java/guesthouse/staffrecruitment/dto/request/ChangeStatusRequest.java) — 전달 데이터 계약。
- [StaffRecruitmentCreateRequest](../src/main/java/guesthouse/staffrecruitment/dto/request/StaffRecruitmentCreateRequest.java) — 전달 데이터 계약; 주요 메서드: `Location`, `WorkingInformation`, `Job`, `Feature`, `Introduction`, `Contact`。
- [OwnerStaffRecruitmentPostDto](../src/main/java/guesthouse/staffrecruitment/dto/response/OwnerStaffRecruitmentPostDto.java) — 전달 데이터 계약; 주요 메서드: `of`。
- [OwnerStaffRecruitmentPostsResponse](../src/main/java/guesthouse/staffrecruitment/dto/response/OwnerStaffRecruitmentPostsResponse.java) — 전달 데이터 계약。
- [QuestionResponse](../src/main/java/guesthouse/staffrecruitment/dto/response/QuestionResponse.java) — 전달 데이터 계약; 주요 메서드: `GuesthouseDTO`, `ProfileDTO`, `QuestionDTO`, `of`。
- [StaffRecruitmentAiDataResponse](../src/main/java/guesthouse/staffrecruitment/dto/response/StaffRecruitmentAiDataResponse.java) — 전달 데이터 계약; 주요 메서드: `Item`。
- [StaffRecruitmentDetailsResponse](../src/main/java/guesthouse/staffrecruitment/dto/response/StaffRecruitmentDetailsResponse.java) — 전달 데이터 계약; 주요 메서드: `from`, `Location`, `WorkingInformation`, `JobSummaryDTO`, `Introduction`, `Feature`, `Contact`。
- [StaffRecruitmentIdResponse](../src/main/java/guesthouse/staffrecruitment/dto/response/StaffRecruitmentIdResponse.java) — 전달 데이터 계약。
- [StaffRecruitmentMapPostDto](../src/main/java/guesthouse/staffrecruitment/dto/response/StaffRecruitmentMapPostDto.java) — 전달 데이터 계약; 주요 메서드: `of`。
- [StaffRecruitmentPostDto](../src/main/java/guesthouse/staffrecruitment/dto/response/StaffRecruitmentPostDto.java) — 전달 데이터 계약; 주요 메서드: `of`。
- [StaffRecruitmentPostsResponse](../src/main/java/guesthouse/staffrecruitment/dto/response/StaffRecruitmentPostsResponse.java) — 전달 데이터 계약。
- [StaffRecruitmentDetailsDTO](../src/main/java/guesthouse/staffrecruitment/dto/StaffRecruitmentDetailsDTO.java) — 전달 데이터 계약; 주요 메서드: `from`。
- [StaffRecruitmentJobDTO](../src/main/java/guesthouse/staffrecruitment/dto/StaffRecruitmentJobDTO.java) — 전달 데이터 계약; 주요 메서드: `from`。
- [StaffRecruitmentErrorCode](../src/main/java/guesthouse/staffrecruitment/exception/StaffRecruitmentErrorCode.java) — 오류 코드·예외; 주요 메서드: `getMessage`, `getStatus`, `getErrorCode`。
- [StaffRecruitmentException](../src/main/java/guesthouse/staffrecruitment/exception/StaffRecruitmentException.java) — 오류 코드·예외。
- [RandomStaffRecruitmentPostDto](../src/main/java/guesthouse/staffrecruitment/random/RandomStaffRecruitmentPostDto.java) — 모듈 협력 타입; 주요 메서드: `of`。
- [RandomStaffRecruitmentPostsResponse](../src/main/java/guesthouse/staffrecruitment/random/RandomStaffRecruitmentPostsResponse.java) — 모듈 협력 타입。
- [StaffRecruitmentCustomRepository](../src/main/java/guesthouse/staffrecruitment/repository/StaffRecruitmentCustomRepository.java) — 데이터 조회·저장 계약。
- [StaffRecruitmentImageRepository](../src/main/java/guesthouse/staffrecruitment/repository/StaffRecruitmentImageRepository.java) — 데이터 조회·저장 계약。
- [StaffRecruitmentJobRepository](../src/main/java/guesthouse/staffrecruitment/repository/StaffRecruitmentJobRepository.java) — 데이터 조회·저장 계약。
- [StaffRecruitmentQuestionsRepository](../src/main/java/guesthouse/staffrecruitment/repository/StaffRecruitmentQuestionsRepository.java) — 데이터 조회·저장 계약。
- [StaffRecruitmentRepository](../src/main/java/guesthouse/staffrecruitment/repository/StaffRecruitmentRepository.java) — 데이터 조회·저장 계약。
- [StaffRecruitmentRepositoryImpl](../src/main/java/guesthouse/staffrecruitment/repository/StaffRecruitmentRepositoryImpl.java) — 데이터 조회·저장 계약; 주요 메서드: `searchByFilter`, `findRandom`。
- [StaffRecruitmentImageMapper](../src/main/java/guesthouse/staffrecruitment/service/StaffRecruitmentImageMapper.java) — 업무 처리; 주요 메서드: `from`。
- [StaffRecruitmentJobMapper](../src/main/java/guesthouse/staffrecruitment/service/StaffRecruitmentJobMapper.java) — 업무 처리; 주요 메서드: `from`。
- [StaffRecruitmentMapper](../src/main/java/guesthouse/staffrecruitment/service/StaffRecruitmentMapper.java) — 업무 처리; 주요 메서드: `from`, `createPoint`, `createContact`, `createFeature`。
- [StaffRecruitmentQuestionMapper](../src/main/java/guesthouse/staffrecruitment/service/StaffRecruitmentQuestionMapper.java) — 업무 처리; 주요 메서드: `from`。
- [StaffRecruitmentService](../src/main/java/guesthouse/staffrecruitment/service/StaffRecruitmentService.java) — 업무 처리; 주요 메서드: `getDetails`, `getActiveRecruitmentsForAi`, `getActiveRecruitmentForAi`, `getStaffRecruitmentMapPosts`, `getStaffRecruitmentById`, `getJobsByRecruitmentId`, `getRepresentativeImageUrls`, `getFirstRepresentativeImageUrls`。
## 회원

- [UserController](../src/main/java/guesthouse/user/controller/UserController.java) — HTTP 요청과 응답; 주요 메서드: `withdraw`, `getProfile`。
- [User](../src/main/java/guesthouse/user/domain/model/User.java) — 영속 상태·매핑; 주요 메서드: `updatePersonalInfo`, `getProfileImageUrl`, `isAdmin`。
- [Gender](../src/main/java/guesthouse/user/domain/vo/Gender.java) — 도메인 값·상태; 주요 메서드: `fromValue`。
- [PersonalInfo](../src/main/java/guesthouse/user/domain/vo/PersonalInfo.java) — 도메인 값·상태。
- [Role](../src/main/java/guesthouse/user/domain/vo/Role.java) — 도메인 값·상태。
- [ProfileDTO](../src/main/java/guesthouse/user/dto/ProfileDTO.java) — 전달 데이터 계약。
- [ProfileResponse](../src/main/java/guesthouse/user/dto/response/ProfileResponse.java) — 전달 데이터 계약; 주요 메서드: `from`。
- [UserErrorCode](../src/main/java/guesthouse/user/exception/UserErrorCode.java) — 오류 코드·예외; 주요 메서드: `getMessage`, `getStatus`, `getErrorCode`。
- [UserException](../src/main/java/guesthouse/user/exception/UserException.java) — 오류 코드·예외。
- [UserRepository](../src/main/java/guesthouse/user/repository/UserRepository.java) — 데이터 조회·저장 계약。
- [AccountWithdrawalService](../src/main/java/guesthouse/user/service/AccountWithdrawalService.java) — 업무 처리; 주요 메서드: `withdraw`。
- [UserService](../src/main/java/guesthouse/user/service/UserService.java) — 업무 처리; 주요 메서드: `findById`, `updatePersonalInfo`, `getProfile`, `validateAdmin`, `validateOwnerStatus`。
- [WithdrawalFileCleanup](../src/main/java/guesthouse/user/service/WithdrawalFileCleanup.java) — 업무 처리; 주요 메서드: `enqueue`, `cleanup`。
- [WithdrawalFileDeletion](../src/main/java/guesthouse/user/service/WithdrawalFileDeletion.java) — 업무 처리; 주요 메서드: `getId`, `getUrl`。
## 찜

- [WishController](../src/main/java/guesthouse/wish/controller/WishController.java) — HTTP 요청과 응답; 주요 메서드: `getMyWishedStaffRecruitments`, `addStaffRecruitmentWish`, `deleteStaffRecruitmentWish`, `getMyWishedGuestHousePosts`, `addGuestHouseWish`, `deleteGuestHouseWish`。
- [Wish](../src/main/java/guesthouse/wish/domain/model/Wish.java) — 영속 상태·매핑。
- [WishResponse](../src/main/java/guesthouse/wish/dto/response/WishResponse.java) — 전달 데이터 계약。
- [WishRepository](../src/main/java/guesthouse/wish/repository/WishRepository.java) — 데이터 조회·저장 계약。
- [WishService](../src/main/java/guesthouse/wish/service/WishService.java) — 업무 처리; 주요 메서드: `isWished`, `addWish`, `deleteWishByStaffRecruitmentId`, `isWishedGuestHousePost`, `addWishGuestHousePost`, `deleteWishByGuestHousePostId`, `deleteWish`, `getMyWishedStaffRecruitments`。

## 설정·배포·SQL 파일

| 파일 | 역할·주의점 |
|---|---|
| `build.gradle`, `settings.gradle` | Java 21·Spring Boot 의존성, 테스트·산출물 설정 |
| `gradlew`, `gradlew.bat`, `gradle/wrapper/*` | 고정 Gradle 버전 실행. 생성된 배포 도구는 직접 수정하지 않는다. |
| `src/main/resources/application.yml` | 공통 OAuth·JWT·파일·AI 설정. 비밀값은 환경변수 참조만 사용한다. |
| `application-local.yml`, `application-dev.yml` | 로컬·운영 프로필의 DB·JPA·Swagger 설정 |
| `src/main/resources/db/manual/*.sql` | 기능별 수동 마이그레이션과 개발용 데이터. 운영 실행 전에 대상 DB·중복 적용 여부를 확인한다. seed SQL은 운영에서 임의 실행하지 않는다. |
| `.github/workflows/cicd-on-prem.yml` | dev/dev-test 빌드·테스트 후 self-hosted 서버 배포 |
| `scripts/provision-apple-encryption-key.js` | 운영 암호화 키 생성·검증. 기존 키를 덮어쓰거나 값을 출력하지 않는다. |
| `src/test/java/**` | 도메인·통합·OpenAPI 계약 검증. 테스트 계정과 임시 파일만 사용한다. |
| `README.md`, `ARCHITECTURE.md`, `STUDY_GUIDE.md` | 실행·구조·학습 흐름 |
