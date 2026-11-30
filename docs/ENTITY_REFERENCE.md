# 엔티티 데이터 사전

Java 엔티티에서 확인한 필드 목록이다. 컬럼명이 아니라 Java 속성명을 표기했다. 실제 컬럼명·nullable·길이·인덱스는 연결된 소스와 운영 스키마를 확인한다.

`TimeEntity`를 상속하면 `createdAt`, `updatedAt`이 추가된다. Embedded 값은 별도 엔티티가 아니며, 컬렉션은 아래에 기재한 보조 테이블에 저장된다.

## AiConversation

[소스](../src/main/java/guesthouse/ai/domain/AiConversation.java) · 테이블: `ai_conversation` · 생성/수정 시각 포함

| 속성 | Java 타입 |
|---|---|
| `id` | `Long` |
| `userId` | `Long` |
| `sessionId` | `String` |
| `title` | `String` |
| `lastMessage` | `String` |
| `contextJson` | `String` |

## AiConversationMessage

[소스](../src/main/java/guesthouse/ai/domain/AiConversationMessage.java) · 테이블: `ai_conversation_message` · 생성/수정 시각 포함

| 속성 | Java 타입 |
|---|---|
| `id` | `Long` |
| `conversationId` | `Long` |
| `role` | `String` |
| `content` | `String` |
| `imageUrl` | `String` |
| `domain` | `String` |
| `confidence` | `Double` |

## Application

[소스](../src/main/java/guesthouse/application/domain/model/Application.java) · 테이블: `application`

| 속성 | Java 타입 |
|---|---|
| `id` | `Long` |
| `user` | `User` |
| `availableStartDate` | `LocalDate` |
| `availableDayOfWeek` | `Set<DayOfWeek>` |
| `selfIntroduction` | `String` |
| `mbti` | `Mbti` |
| `style` | `Set<Style>` |
| `instagramId` | `String` |
| `imageUrl` | `String` |

컬렉션 테이블: `available_day_of_week`, `style`.

## QuestionAnswer

[소스](../src/main/java/guesthouse/application/domain/model/QuestionAnswer.java) · 테이블: `question_answer`

| 속성 | Java 타입 |
|---|---|
| `id` | `Long` |
| `applicationRecordId` | `Long` |
| `question` | `String` |
| `content` | `String` |

## ApplicationRecord

[소스](../src/main/java/guesthouse/application_record/domain/model/ApplicationRecord.java) · 테이블: `application_record` · 생성/수정 시각 포함

| 속성 | Java 타입 |
|---|---|
| `id` | `Long` |
| `staffRecruitmentId` | `Long` |
| `userId` | `Long` |
| `staffRecruitmentTitle` | `String` |
| `staffRecruitmentRegion` | `Region` |
| `staffRecruitmentImageUrl` | `String` |
| `applicationSnapShot` | `String` |
| `status` | `Status` |

## Certificate

[소스](../src/main/java/guesthouse/certificate/domain/model/Certificate.java) · 테이블: `certificate` · 생성/수정 시각 포함

| 속성 | Java 타입 |
|---|---|
| `id` | `Long` |
| `userId` | `Long` |
| `ownerName` | `String` |
| `guestHouseName` | `String` |
| `phoneNumber` | `String` |
| `fileUrl` | `String` |
| `status` | `Status` |
| `certificateType` | `CertificateType` |

## ChatMessage

[소스](../src/main/java/guesthouse/chat/domain/model/ChatMessage.java) · 테이블: `chat_message` · 생성/수정 시각 포함

| 속성 | Java 타입 |
|---|---|
| `id` | `Long` |
| `chatRoomId` | `Long` |
| `senderId` | `Long` |
| `content` | `String` |
| `isRead` | `Boolean` |

## ChatRoom

[소스](../src/main/java/guesthouse/chat/domain/model/ChatRoom.java) · 테이블: `chat_room` · 생성/수정 시각 포함

| 속성 | Java 타입 |
|---|---|
| `id` | `Long` |
| `applicationRecordId` | `Long` |
| `staffRecruitmentId` | `Long` |
| `guestHousePostId` | `Long` |
| `staffRecruitmentTitle` | `String` |
| `ownerId` | `Long` |
| `applicantId` | `Long` |
| `lastMessage` | `String` |
| `lastMessageAt` | `LocalDateTime` |

## Amenity

[소스](../src/main/java/guesthouse/guestHousePost/domain/model/Amenity.java) · 테이블: `amenity`

| 속성 | Java 타입 |
|---|---|
| `id` | `Long` |
| `value` | `String` |
| `guestHousePostId` | `Long` |

## GuestHousePost

[소스](../src/main/java/guesthouse/guestHousePost/domain/model/GuestHousePost.java) · 테이블: `guest_house_post`

| 속성 | Java 타입 |
|---|---|
| `id` | `Long` |
| `ownerId` | `Long` |
| `guestHouseName` | `String` |
| `region` | `Region` |
| `lotNumberAddress` | `String` |
| `roadNameAddress` | `String` |
| `coordinates` | `Point` |
| `introduction` | `String` |
| `moods` | `Set<Mood>` |
| `contact` | `Contact` |
| `ownerMessage` | `String` |
| `status` | `Status` |

컬렉션 테이블: `mood`.

## GuestHousePostImage

[소스](../src/main/java/guesthouse/guestHousePost/domain/model/GuestHousePostImage.java) · 테이블: `guest_house_post_image`

| 속성 | Java 타입 |
|---|---|
| `id` | `Long` |
| `guestHousePostId` | `Long` |
| `imageUrl` | `String` |
| `index` | `int` |

## Party

[소스](../src/main/java/guesthouse/guestHousePost/domain/model/Party.java) · 테이블: `party`

| 속성 | Java 타입 |
|---|---|
| `id` | `Long` |
| `guestHousePostId` | `Long` |
| `partyType` | `PartyType` |
| `otherPartyType` | `String` |
| `startTime` | `LocalTime` |
| `endTime` | `LocalTime` |
| `weeklyDays` | `Set<DayOfWeek>` |
| `place` | `String` |
| `moods` | `String` |
| `isExternalGuestAllowed` | `Boolean` |
| `guestFee` | `Long` |
| `externalGuestFee` | `Long` |
| `information` | `String` |

컬렉션 테이블: `weekly_day`.

## PartyImage

[소스](../src/main/java/guesthouse/guestHousePost/domain/model/PartyImage.java) · 테이블: `party_image`

| 속성 | Java 타입 |
|---|---|
| `id` | `Long` |
| `partyId` | `Long` |
| `imageUrl` | `String` |
| `index` | `int` |

## Room

[소스](../src/main/java/guesthouse/guestHousePost/domain/model/Room.java) · 테이블: `room`

| 속성 | Java 타입 |
|---|---|
| `id` | `Long` |
| `guestHousePostId` | `Long` |
| `name` | `String` |
| `type` | `RoomType` |
| `headCount` | `Integer` |
| `checkInTime` | `LocalTime` |
| `checkOutTime` | `LocalTime` |
| `pricePerNight` | `Integer` |

## RoomImage

[소스](../src/main/java/guesthouse/guestHousePost/domain/model/RoomImage.java) · 테이블: `room_image`

| 속성 | Java 타입 |
|---|---|
| `id` | `Long` |
| `roomId` | `Long` |
| `imageUrl` | `String` |
| `index` | `int` |

## Notification

[소스](../src/main/java/guesthouse/notification/domain/model/Notification.java) · 테이블: `notification` · 생성/수정 시각 포함

| 속성 | Java 타입 |
|---|---|
| `id` | `Long` |
| `receiverId` | `Long` |
| `type` | `NotificationType` |
| `title` | `String` |
| `content` | `String` |
| `targetType` | `NotificationTargetType` |
| `targetId` | `Long` |
| `isRead` | `Boolean` |

## NotificationSetting

[소스](../src/main/java/guesthouse/notification/domain/model/NotificationSetting.java) · 테이블: `notification_setting` · 생성/수정 시각 포함

| 속성 | Java 타입 |
|---|---|
| `id` | `Long` |
| `userId` | `Long` |
| `pushEnabled` | `Boolean` |
| `chatPushEnabled` | `Boolean` |

## PushToken

[소스](../src/main/java/guesthouse/notification/domain/model/PushToken.java) · 테이블: `push_token` · 생성/수정 시각 포함

| 속성 | Java 타입 |
|---|---|
| `id` | `Long` |
| `userId` | `Long` |
| `token` | `String` |
| `platform` | `String` |
| `isActive` | `Boolean` |

## Oauth2Account

[소스](../src/main/java/guesthouse/oauth2/domain/model/Oauth2Account.java) · 테이블: `oauth2account` · 생성/수정 시각 포함

| 속성 | Java 타입 |
|---|---|
| `id` | `Long` |
| `userId` | `Long` |
| `provider` | `Provider` |
| `socialId` | `String` |
| `appleRefreshToken` | `String` |

## ReviewAnalysisCache

[소스](../src/main/java/guesthouse/review/analysis/domain/ReviewAnalysisCache.java) · 테이블: `review_analysis_cache`

| 속성 | Java 타입 |
|---|---|
| `guestHousePostId` | `Long` |
| `sourceFingerprint` | `String` |
| `categoriesJson` | `String` |
| `keywordsJson` | `String` |
| `report` | `String` |
| `reviewCount` | `long` |
| `analyzedAt` | `LocalDateTime` |

## Review

[소스](../src/main/java/guesthouse/review/domain/model/Review.java) · 테이블: `review` · 생성/수정 시각 포함

| 속성 | Java 타입 |
|---|---|
| `id` | `Long` |
| `targetType` | `ReviewTargetType` |
| `guestHousePostId` | `Long` |
| `staffRecruitmentId` | `Long` |
| `userId` | `Long` |
| `rating` | `BigDecimal` |
| `content` | `String` |
| `status` | `ReviewStatus` |

## ReviewImage

[소스](../src/main/java/guesthouse/review/domain/model/ReviewImage.java) · 테이블: `review_image`

| 속성 | Java 타입 |
|---|---|
| `id` | `Long` |
| `reviewId` | `Long` |
| `imageUrl` | `String` |
| `index` | `int` |

## StaffRecruitment

[소스](../src/main/java/guesthouse/staffrecruitment/domain/model/StaffRecruitment.java) · 테이블: `staff_recruitment` · 생성/수정 시각 포함

| 속성 | Java 타입 |
|---|---|
| `id` | `Long` |
| `ownerId` | `Long` |
| `title` | `String` |
| `guestHouseName` | `String` |
| `region` | `Region` |
| `lotNumberAddress` | `String` |
| `roadNameAddress` | `String` |
| `coordinates` | `Point` |
| `startDate` | `LocalDate` |
| `workingPeriod` | `WorkingPeriod` |
| `content` | `String` |
| `feature` | `Feature` |
| `contact` | `Contact` |
| `ownerMessage` | `String` |
| `viewCount` | `int` |
| `status` | `Status` |

## StaffRecruitmentImage

[소스](../src/main/java/guesthouse/staffrecruitment/domain/model/StaffRecruitmentImage.java) · 테이블: `staff_recruitment_image` · 생성/수정 시각 포함

| 속성 | Java 타입 |
|---|---|
| `id` | `Long` |
| `staffRecruitmentId` | `Long` |
| `type` | `StaffRecruitmentImageType` |
| `imageUrl` | `String` |
| `index` | `int` |

## StaffRecruitmentJob

[소스](../src/main/java/guesthouse/staffrecruitment/domain/model/StaffRecruitmentJob.java) · 테이블: `staff_recruitment_job` · 생성/수정 시각 포함

| 속성 | Java 타입 |
|---|---|
| `id` | `Long` |
| `staffRecruitmentId` | `Long` |
| `name` | `String` |
| `startTime` | `LocalTime` |
| `endTime` | `LocalTime` |
| `job` | `String` |
| `standard` | `WorkType` |
| `workDays` | `Integer` |
| `restDays` | `Integer` |
| `workScheduleType` | `WorkScheduleType` |

## StaffRecruitmentQuestion

[소스](../src/main/java/guesthouse/staffrecruitment/domain/model/StaffRecruitmentQuestion.java) · 테이블: `staff_recruitment_question` · 생성/수정 시각 포함

| 속성 | Java 타입 |
|---|---|
| `id` | `Long` |
| `staffRecruitmentId` | `Long` |
| `content` | `String` |

## User

[소스](../src/main/java/guesthouse/user/domain/model/User.java) · 테이블: `uuser` · 생성/수정 시각 포함

| 속성 | Java 타입 |
|---|---|
| `id` | `Long` |
| `personalInfo` | `PersonalInfo` |
| `profileImageUrl` | `String` |
| `role` | `Role` |

## WithdrawalFileDeletion

[소스](../src/main/java/guesthouse/user/service/WithdrawalFileDeletion.java) · 테이블: `withdrawal_file_deletion`

회원 탈퇴와 AI 대화 삭제에서 공유하는 파일 정리 큐다. 관련 DB 삭제가 커밋된 뒤 파일을 정리하고 완료된 작업을 제거한다.

| 속성 | Java 타입 |
|---|---|
| `id` | `Long` |
| `url` | `String` |

## Wish

[소스](../src/main/java/guesthouse/wish/domain/model/Wish.java) · 테이블: `wish`

| 속성 | Java 타입 |
|---|---|
| `id` | `Long` |
| `staffRecruitmentId` | `Long` |
| `guestHousePostId` | `Long` |
| `userId` | `Long` |

## 엔티티가 아닌 값

`User.personalInfo`는 이름·전화번호·생년월일·성별을 묶는 Embedded 값이다. `GuestHousePost.contact`와 공고 연락처도 각 소유 테이블의 컬럼으로 저장된다. `Point` 좌표는 MySQL 공간 타입을 사용하므로 H2 테스트에서 운영 DDL을 그대로 재현하지 못하는 부분이 있다.

DB 외래 키와 업무상 ID 참조의 차이는 [ERD·구조도](DATA_AND_ARCHITECTURE.md)를 참고한다.
