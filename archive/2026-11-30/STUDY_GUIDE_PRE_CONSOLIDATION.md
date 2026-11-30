# Geharbang-BE 학습 가이드

이 문서는 Geharbang-BE 코드를 읽으면서 같이 공부하면 좋은 주제를 정리한 문서다.
단순히 백엔드 기술 키워드를 나열하는 것이 아니라, 실제 프로젝트 코드에서 해당 개념이 어디에 쓰이는지를 기준으로 정리한다.

---

## 1. Spring Boot 계층 구조

### 공부할 것

- Controller, Service, Repository의 역할 분리
- DTO와 Entity를 분리하는 이유
- 요청 검증, 비즈니스 로직, DB 접근이 각각 어느 계층에 있어야 하는지

### 이 프로젝트에서 보는 곳

| 주제 | 코드 |
|------|------|
| 게스트하우스 API 진입점 | `src/main/java/guesthouse/guestHousePost/controller/GuestHousePostController.java` |
| 게스트하우스 비즈니스 로직 | `src/main/java/guesthouse/guestHousePost/service/GuestHousePostService.java` |
| 스텝 공고 API 진입점 | `src/main/java/guesthouse/staffrecruitment/controller/StaffRecruitmentController.java` |
| 스텝 공고 비즈니스 로직 | `src/main/java/guesthouse/staffrecruitment/service/StaffRecruitmentService.java` |
| 사용자/권한 공통 로직 | `src/main/java/guesthouse/user/service/UserService.java` |

### 코드에서 확인할 포인트

- Controller는 HTTP 요청을 받고 Service를 호출한 뒤 응답을 만든다.
- Service는 `@Transactional` 경계 안에서 엔티티 조회, 권한 검증, 저장/삭제를 조합한다.
- Mapper 클래스는 request DTO를 Entity로 바꾸는 변환 책임을 가진다.

### 직접 해볼 것

- `POST /api/v1/guest-houses` 요청이 Controller에서 시작해 어떤 Repository 저장까지 이어지는지 따라가 보기
- `PUT /api/v1/guest-houses/{id}` 수정 API에서 Controller와 Service가 각각 맡는 일을 구분해 보기

---

## 2. JPA Entity와 연관 데이터 저장

### 공부할 것

- Entity, Value Object, Embedded 타입
- ID 기반 연관과 JPA 연관관계의 차이
- `saveAll`, `deleteBy...`, dirty checking
- `@Transactional`이 없으면 변경 감지가 동작하지 않는 이유

### 이 프로젝트에서 보는 곳

| 주제 | 코드 |
|------|------|
| 게스트하우스 본문 수정 | `GuestHousePostService.updateGuestHousePost()` |
| 게스트하우스 이미지/편의시설/파티/객실 저장 | `GuestHousePostService.create()`, `saveParties()`, `saveRooms()` |
| 스텝 공고 직무/이미지/질문 저장 | `StaffRecruitmentService` |
| 공통 생성/수정 시각 | `src/main/java/guesthouse/common/domain/TimeEntity.java` |

### 코드에서 확인할 포인트

- 게스트하우스 수정 API는 전체 교체형 PUT이다.
- 본문 엔티티는 `guestHousePost.update(...)`로 변경하고, 하위 목록은 삭제 후 다시 저장한다.
- 이미지, 편의시설, 파티, 객실은 요청 body에 빠지면 삭제된 것으로 처리된다.

### 직접 해볼 것

- `updateGuestHousePost()`에서 `deleteParties`, `deleteRooms`, 이미지 삭제가 왜 필요한지 설명해 보기
- 하위 목록을 삭제 후 재저장하지 않고 부분 수정으로 바꾸려면 어떤 식별자가 추가로 필요한지 생각해 보기

---

## 3. 트랜잭션과 데이터 일관성

### 공부할 것

- `@Transactional`과 `@Transactional(readOnly = true)`
- 하나의 요청에서 여러 테이블을 수정할 때 rollback이 필요한 이유
- JPA dirty checking

### 이 프로젝트에서 보는 곳

| 주제 | 코드 |
|------|------|
| 여러 테이블 저장 | `GuestHousePostService.create()` |
| 여러 테이블 수정 | `GuestHousePostService.updateGuestHousePost()` |
| 인증서 승인/거부 | `CertificateService.decide()` |
| 유저 개인정보 수정 | `UserService.updatePersonalInfo()` |

### 코드에서 확인할 포인트

- 게스트하우스 등록/수정은 본문, 이미지, 편의시설, 파티, 객실을 함께 처리하므로 하나의 트랜잭션이어야 한다.
- 인증서 승인/거부는 `Certificate` 엔티티를 조회한 뒤 `certificate.decide(isApproved)`로 상태를 바꾼다.

### 직접 해볼 것

- `@Transactional`을 제거하면 어떤 변경이 DB에 반영되지 않을 수 있는지 코드 기준으로 설명해 보기
- 파일 업로드처럼 DB 밖의 작업과 DB 트랜잭션이 함께 있을 때 어떤 문제가 생길 수 있는지 정리하기

---

## 4. 인증, JWT, 커스텀 ArgumentResolver

### 공부할 것

- OAuth2 로그인 흐름
- JWT access token 생성/검증
- Spring MVC ArgumentResolver
- Spring Security 없이 인증을 처리할 때의 장단점

### 이 프로젝트에서 보는 곳

| 주제 | 코드 |
|------|------|
| 카카오/구글 로그인 API | `src/main/java/guesthouse/oauth2/controller/Oauth2Controller.java` |
| 로그인 사용자 생성/조회 | `src/main/java/guesthouse/oauth2/service/AuthService.java` |
| JWT 생성/파싱 | `src/main/java/guesthouse/oauth2/service/TokenProcessor.java` |
| 컨트롤러 userId 주입 어노테이션 | `src/main/java/guesthouse/common/annotation/UserId.java` |
| Swagger에서 `@UserId` 숨김 처리 | `src/main/java/guesthouse/common/config/UserIdParameterCustomizer.java` |

### 코드에서 확인할 포인트

- `TokenProcessor`는 access token과 refresh token의 subject를 `AT`, `RT`로 구분한다.
- Controller는 `@UserId Long userId`만 받고, 토큰 파싱 과정은 공통 처리로 숨긴다.
- `@UserId(required = false)`는 비로그인 사용자도 접근 가능한 공개 조회 API에서 사용된다.

### 직접 해볼 것

- `GET /api/v1/guest-houses`에서 로그인/비로그인일 때 `isWished`가 어떻게 달라지는지 따라가기
- `GET /api/v1/guest-houses/{guestHousePostId}/details`에서 `@UserId(required = false)`가 상세 응답의 `isWished`로 이어지는 흐름 따라가기
- 목록 DTO에서 boolean 필드가 `wished`가 아니라 `isWished`로 직렬화되어야 하는 이유를 확인하기
- 만료된 JWT가 들어오면 어떤 예외 코드가 내려가는지 `TokenProcessor`와 예외 계층에서 확인하기

---

## 5. 권한 모델: 사장님과 시스템 운영자

### 공부할 것

- 인증과 인가의 차이
- 역할 기반 권한과 상태 기반 권한
- 403과 404를 어떤 기준으로 나눌지

### 이 프로젝트에서 보는 곳

| 권한 | 코드 |
|------|------|
| 사장님 인증 상태 확인 | `UserService.validateOwnerStatus()` |
| 시스템 운영자 확인 | `UserService.validateAdmin()` |
| 인증서 제출/승인/거부 | `CertificateService` |
| 게스트하우스 등록/수정 권한 | `GuestHousePostService.create()`, `updateGuestHousePost()` |
| 스텝 공고 등록/수정 권한 | `StaffRecruitmentService` |

### 코드에서 확인할 포인트

- 사장님 기능은 인증서 `Status.승인_완료` 여부로 판단하되, 시스템 운영자(`User.role == 운영자`)도 등록/수정 권한을 통과한다.
- 시스템 운영자 기능은 `User.role == 운영자`인 경우에만 허용된다.
- 수정/삭제/상태 변경은 권한 검증 뒤 본인 게시글인지 `existsByOwnerIdAndId()`로 확인한다.

### 직접 해볼 것

- 사장님 권한이 없고 관리자도 아닌 사용자가 게스트하우스 등록을 요청하면 어느 코드에서 막히는지 따라가기
- 관리자 계정이 인증서 `승인_완료` 없이도 게스트하우스/스텝 공고 등록 권한을 통과하는 흐름 따라가기
- 본인 글이 아닌 게시글을 수정하려는 경우 현재 404로 처리되는 이유를 설명해 보기

---

## 6. Querydsl과 동적 검색 조건

### 공부할 것

- Querydsl Q 클래스
- 동적 where 조건에서 `null`을 반환하는 패턴
- `leftJoin`, `groupBy`, `having`
- 페이지네이션과 정렬

### 이 프로젝트에서 보는 곳

| 주제 | 코드 |
|------|------|
| 게스트하우스 필터 검색 | `src/main/java/guesthouse/guestHousePost/repository/GuestHousePostRepositoryImpl.java` |
| 스텝 공고 필터 검색 | `src/main/java/guesthouse/staffrecruitment/repository/StaffRecruitmentRepositoryImpl.java` |
| Querydsl 설정 | `src/main/java/guesthouse/common/config/QuerydslConfig.java` |

### 코드에서 확인할 포인트

- 검색 조건이 없으면 `BooleanExpression`에서 `null`을 반환하고 Querydsl이 해당 조건을 무시한다.
- 게스트하우스 편의시설 필터는 `groupBy`와 `having`으로 선택한 편의시설 개수와 매칭한다.
- 객실 인원은 DB에 숫자 `headCount`로 저장하지만, 목록 필터는 `RoomHeadCount` 버킷을 받는다. `_1인실`, `_2인실`, `_3인이상`이 각각 `eq(1)`, `eq(2)`, `goe(3)` 조건으로 바뀌는 흐름을 확인한다.
- 랜덤 추천은 MySQL의 `RAND()`를 사용한다.

### 직접 해볼 것

- 게스트하우스 목록에서 `region`, `amenities`, `moods` 조건이 각각 어떤 SQL 조건으로 바뀌는지 설명해 보기
- `headCountType=_3인이상` 필터가 숫자 컬럼 `room.headCount >= 3` 조건으로 바뀌는 과정을 따라가기
- `찜_많은순`이 `wish.guestHousePostId` / `wish.staffRecruitmentId`별 count 서브쿼리로 정렬되는 흐름을 따라가기
- `/api/v1/wish/guest-houses/my`, `/api/v1/wish/staff-recruitment/my`가 `wish` 테이블의 대상 ID를 기준으로 기존 목록 DTO를 재사용하는 흐름을 따라가기

---

## 7. 요청 검증과 Swagger 문서화

### 공부할 것

- Bean Validation: `@NotNull`, `@NotEmpty`, `@Valid`
- nested DTO 검증
- springdoc-openapi와 `@Schema`, `@Operation`
- Swagger schema 이름 충돌

### 이 프로젝트에서 보는 곳

| 주제 | 코드 |
|------|------|
| 게스트하우스 등록/수정 요청 DTO | `src/main/java/guesthouse/guestHousePost/dto/request/GuestHouseCreateRequest.java` |
| 상태 변경 요청 DTO | `src/main/java/guesthouse/guestHousePost/dto/request/ChangeStatusRequest.java` |
| Swagger 기본 설정 | `src/main/java/guesthouse/common/config/OpenApiConfig.java` |
| `@UserId` Swagger 숨김 | `src/main/java/guesthouse/common/config/UserIdParameterCustomizer.java` |

### 코드에서 확인할 포인트

- Controller에서 `@RequestBody @Valid`를 붙여야 DTO 검증이 실행된다.
- 같은 이름의 nested record가 여러 도메인에 있으면 Swagger schema 이름이 충돌할 수 있다.
- 상태 변경 요청은 `status`가 null이면 안 되므로 `@NotNull`이 필요하다.

### 직접 해볼 것

- Swagger에서 `PUT /api/v1/guest-houses/{id}` 요청 schema가 어떤 이름으로 표시되는지 확인하기
- DTO 필수값이 빠졌을 때 현재 어떤 응답이 내려오는지 테스트하고, `MethodArgumentNotValidException` 처리 필요성을 정리하기

---

## 7-1. 수동 마이그레이션과 시드 순서

### 공부할 것

- enum 값 변경과 기존 데이터 백필
- 컬럼 타입 변경 마이그레이션
- 시드 데이터 실행 순서

### 이 프로젝트에서 보는 곳

| 주제 | 코드 |
|------|------|
| 지역 enum 개편 | `src/main/resources/db/manual/20260717_change_region_values.sql` |
| 분위기 enum 개편 | `src/main/resources/db/manual/20260719_change_mood_values.sql` |
| 객실 타입 기타 추가 | `src/main/resources/db/manual/20260721_add_etc_room_type.sql` |
| 객실 인원 숫자화 | `src/main/resources/db/manual/20260722_change_room_head_count_to_number.sql` |
| 현실형 로컬 시드 | `src/main/resources/db/manual/20260723_seed_realistic_local_data.sql` |

### 코드에서 확인할 포인트

- 새 enum 값이나 새 컬럼 타입을 사용하는 시드 파일은 해당 마이그레이션보다 뒤 날짜여야 한다.
- `head_count`는 기존 enum 문자열을 임시 숫자 컬럼에 백필한 뒤 기존 컬럼을 삭제하고 리네임한다.
- 기존 `_3인이상` 데이터는 대표값 `3`으로 백필한다. 이후 필터는 `>= 3`으로 동작한다.

### 직접 해볼 것

- `find src/main/resources/db/manual -maxdepth 1 -type f | sort`로 실행 순서를 확인하기
- 새 시드가 특정 마이그레이션의 결과를 전제로 할 때 파일명 날짜가 올바른지 점검하기

---

## 8. 예외 처리 설계

### 공부할 것

- 도메인별 ErrorCode
- 커스텀 예외와 공통 예외 응답
- 예외를 HTTP status로 매핑하는 방식

### 이 프로젝트에서 보는 곳

| 주제 | 코드 |
|------|------|
| 공통 예외 응답 | `src/main/java/guesthouse/common/exception/GlobalExceptionHandler.java` |
| 공통 예외 부모 | `src/main/java/guesthouse/common/exception/GuestHouseException.java` |
| 게스트하우스 예외 | `src/main/java/guesthouse/guestHousePost/exception/GuestHousePostErrorCode.java` |
| 유저 예외 | `src/main/java/guesthouse/user/exception/UserErrorCode.java` |
| 지원 예외 | `src/main/java/guesthouse/application/exception/ApplicationErrorCode.java` |

### 코드에서 확인할 포인트

- `GlobalExceptionHandler`는 현재 `GuestHouseException` 계층만 처리한다.
- 일부 코드에서 `IllegalArgumentException`이 사용되면 공통 응답 형식으로 처리되지 않을 수 있다.
- `getGuestHousePostById()`는 `GuestHousePostException(GuestHousePostErrorCode.NOT_FOUND)`를 사용해 404 도메인 에러로 내려간다.

### 직접 해볼 것

- 새 조회/수정 로직을 추가할 때 `IllegalArgumentException` 대신 도메인 예외를 쓰면 어떤 장점이 있는지 정리하기
- Bean Validation 예외와 JWT 예외가 공통 응답 형식으로 내려가는지 확인하기

---

## 9. 파일 업로드와 정적 파일 서빙

### 공부할 것

- `MultipartFile`
- 서버 로컬 저장과 DB URL 저장 분리
- nginx 정적 파일 서빙
- 파일명 충돌 방지와 확장자 검증

### 이 프로젝트에서 보는 곳

| 주제 | 코드 |
|------|------|
| 지원서 이미지 업로드 | `src/main/java/guesthouse/application/service/ImageService.java` |
| 인증서 파일 업로드 | `src/main/java/guesthouse/certificate/service/CertificateService.java` |
| 파일 URL 응답 | `CertificateService.URL_PREFIX` |
| 업로드 경로 설명 | `ARCHITECTURE.md`의 인프라 및 실행 환경 |

### 코드에서 확인할 포인트

- 인증서 파일은 `jpeg`, `jpg`, `pdf`, `png`만 허용한다.
- 파일은 서버 디렉토리에 저장하고 DB에는 `/files/certifications/...` 같은 URL path만 저장한다.
- 운영 환경에서는 nginx가 해당 파일 경로를 외부로 서빙한다.

### 직접 해볼 것

- 이미지 업로드 API 응답 URL이 DB 저장 값과 nginx 서빙 경로에서 어떻게 이어지는지 그려 보기
- 확장자 검증만으로 충분한지, MIME type 검증이 필요한지 생각해 보기

---

## 10. 인프라, Docker, CI/CD

### 공부할 것

- Docker image와 container의 차이
- docker compose
- GitHub Actions artifact
- self-hosted runner
- Spring profile과 환경변수

### 이 프로젝트에서 보는 곳

| 주제 | 코드/문서 |
|------|-----------|
| 운영 구조 | `ARCHITECTURE.md`의 인프라 및 실행 환경 |
| 협업 배포 규칙 | `COLLABORATION_GUIDE.md`의 빌드 및 배포 |
| GitHub Actions | `.github/workflows/cicd-on-prem.yml` |
| 프로필별 설정 | `src/main/resources/application-*.yml` |
| 테스트 설정 | `src/test/resources/application-test.yml` |

### 코드에서 확인할 포인트

- `dev` push 후 새 코드 반영은 JAR artifact 복사, Docker image 재빌드, `server-dev` 재생성이 모두 성공해야 한다.
- `server-mysql`, `server-nginx`는 애플리케이션 코드 변경만으로 재시작하지 않는다.
- 운영 서버는 `dev` profile, 테스트는 H2 기반 `test` profile을 사용한다.

### 직접 해볼 것

- `docker image inspect server:geharbang`와 `docker exec server-dev stat /server/dev.jar`로 새 코드 반영 여부를 확인해 보기
- Swagger에 새 API가 나타나지만 실제 서버에 없는 경우 어떤 배포 단계가 실패했을지 역추적해 보기
- 공개 목록 API가 운영 DB 데이터 때문에 500이 날 수 있으므로, 배포 후 `pageNumber=0` 목록과 `찜_많은순` 정렬을 실제로 호출해 보기
- 공개 상세 API와 내가 찜한 목록 API도 함께 호출해서 `isWished`, `401 LOGIN_REQUIRED`, `404 미반영` 여부를 구분해 보기
- 한글 query string은 curl에서 `--data-urlencode 'sort=찜_많은순'`처럼 인코딩해서 호출해 보기

---

## 11. 테스트 전략

### 공부할 것

- Spring Boot 통합 테스트
- H2와 MySQL 차이
- Service 단위 테스트와 Repository 테스트
- 권한/예외/트랜잭션 테스트

### 이 프로젝트에서 보는 곳

| 주제 | 코드 |
|------|------|
| 현재 테스트 진입점 | `src/test/java/guesthouse/guesthouse/GuestHouseApplicationTests.java` |
| 테스트 profile | `src/test/resources/application-test.yml` |

### 직접 해볼 것

- `GuestHousePostService.updateGuestHousePost()`에 대해 다음 케이스를 테스트로 작성해 보기
- 승인된 사장님이 본인 글을 수정하면 성공
- 승인되지 않은 사용자는 403 성격의 예외
- 본인 글이 아니면 not found 예외
- 수정 요청에서 하위 목록이 바뀌면 기존 목록이 삭제되고 새로 저장됨

---

## 12. 알림 서비스 설계와 구현 가이드

알림은 처음부터 푸시까지 한 번에 붙이기보다, **인앱 알림 저장 → 조회/읽음 처리 → 푸시 발송** 순서로 확장하는 것이 안정적이다.
DB에 남는 인앱 알림이 기준 데이터가 되고, 푸시는 그 알림을 사용자 기기로 전달하는 부가 채널로 본다.

### 공부할 것

- 도메인 이벤트와 알림 트리거 분리
- 알림 테이블 설계와 읽음 처리
- 사용자별 알림 조회 페이지네이션
- Expo Push Notification 발송 흐름
- 외부 API 호출 실패와 DB 트랜잭션 분리

### 추천 도메인 구조

```
notification/
├── controller/NotificationController.java
├── controller/PushTokenController.java
├── service/NotificationService.java
├── service/ExpoPushService.java
├── service/PushTokenService.java
├── repository/NotificationRepository.java
├── repository/PushTokenRepository.java
├── domain/model/Notification.java
├── domain/model/PushToken.java
├── domain/vo/NotificationType.java
├── domain/vo/NotificationTargetType.java
├── dto/request/PushTokenRegisterRequest.java
├── dto/response/NotificationDto.java
├── dto/response/NotificationsResponse.java
└── dto/response/UnreadNotificationCountResponse.java
```

현재 구현은 인앱 알림 저장 후 Expo Push API 발송까지 포함한다.

### 1단계: 인앱 알림

먼저 DB에 알림이 쌓이고 앱에서 볼 수 있는 구조를 만든다.

**Notification 엔티티 필드 예시:**

| 필드 | 타입 | 설명 |
|------|------|------|
| `id` | Long | 알림 ID |
| `receiverId` | Long | 알림 받을 유저 ID |
| `type` | NotificationType | 알림 종류 |
| `title` | String | 알림 제목 |
| `content` | String | 알림 내용 |
| `targetType` | NotificationTargetType | 이동 대상 타입. 예: `STAFF_RECRUITMENT`, `CERTIFICATE`, `APPLICATION_RECORD`, `CHAT_ROOM` |
| `targetId` | Long | 이동 대상 ID |
| `isRead` | Boolean | 읽음 여부 |
| `createdAt` | LocalDateTime | 생성 시각 |

**NotificationType 예시:**

| 타입 | 발생 시점 | 수신자 |
|------|----------|--------|
| `CERTIFICATE_APPROVED` | 사장님 인증 승인 | 인증 신청자 |
| `CERTIFICATE_REJECTED` | 사장님 인증 거절 | 인증 신청자 |
| `STAFF_APPLICATION_CREATED` | 스텝 공고에 지원 발생 | 공고 작성자 |
| `APPLICATION_ACCEPTED` | 지원서 합격 처리 | 지원자 |
| `CHAT_MESSAGE_CREATED` | 채팅 메시지 수신 | 채팅 상대방 |

### 2단계: API

| Method | Endpoint | 설명 |
|--------|----------|------|
| `GET` | `/api/v1/notifications?pageNumber=0` | 내 알림 목록 조회 |
| `GET` | `/api/v1/notifications/unread-count` | 읽지 않은 알림 개수 조회 |
| `PATCH` | `/api/v1/notifications/{id}/read` | 단일 알림 읽음 처리 |
| `PATCH` | `/api/v1/notifications/read-all` | 전체 알림 읽음 처리 |

모든 API는 `@UserId Long userId`가 필요하다. 알림 조회/읽음 처리는 반드시 `receiverId == userId` 조건으로 제한한다.

### 3단계: 알림 생성 지점

기존 서비스 로직 안에서 상태 변경이 확정된 뒤 `NotificationService`의 이벤트별 생성 메서드를 호출한다.

| 기존 로직 | 추가할 알림 |
|----------|-------------|
| `CertificateService.decide()` | 승인/거절 결과를 인증 신청자에게 알림 |
| `ApplicationRecordService.apply()` | 새 지원 발생을 공고 작성자에게 알림 |
| `ApplicationRecordService.approveApplicationRecord()` | 합격 결과를 지원자에게 알림 |
| `ChatService.sendMessage()` | 새 채팅 메시지를 상대방에게 알림 |

트랜잭션 안에서는 우선 DB 알림만 저장한다. 푸시 발송은 실패해도 핵심 비즈니스 로직이 rollback되지 않도록 별도 서비스에서 처리하는 편이 안전하다.

현재 구현된 인앱 알림 API는 모두 인증이 필요하며, 목록 조회는 `pageNumber`를 0부터 받고 최신순으로 10개씩 반환한다.
읽음 처리 API는 `id`뿐 아니라 `receiverId == userId` 조건으로 조회해서 다른 사용자의 알림을 읽음 처리할 수 없게 한다.

### 4단계: 푸시 토큰 저장

Expo push를 붙일 때는 사용자 기기 토큰을 저장해야 한다.

**PushToken 엔티티 필드 예시:**

| 필드 | 타입 | 설명 |
|------|------|------|
| `id` | Long | 토큰 ID |
| `userId` | Long | 소유자 |
| `token` | String | Expo push token |
| `platform` | String | `ios`, `android` 등 플랫폼 |
| `isActive` | Boolean | 발송 가능 여부 |
| `updatedAt` | LocalDateTime | 갱신 시각 |

**API 예시:**

| Method | Endpoint | 설명 |
|--------|----------|------|
| `POST` | `/api/v1/push-tokens` | 내 Expo push token 저장/갱신 |
| `DELETE` | `/api/v1/push-tokens` | 로그아웃/알림 해제 시 토큰 비활성화 |

등록/해제 요청 body는 `token`, `platform`을 받는다. 같은 토큰이 다시 등록되면 기존 row를 활성화하고 소유자/플랫폼을 갱신한다.

### 5단계: Expo Push 발송

`PushNotificationService`에서 Expo Push API로 요청을 보낸다.

구현 원칙:

- DB 알림 저장이 1순위, 푸시는 2순위
- Expo API 실패 시 로그만 남기고 핵심 요청은 성공 처리
- Expo API 호출은 짧은 timeout을 둬서 사용자 요청을 오래 붙잡지 않음
- 잘못된 토큰 응답이 오면 해당 push token을 비활성화
- 민감한 개인정보는 푸시 본문에 넣지 않음

현재 `NotificationService.create(...)`는 알림 저장 후 `ExpoPushService.send(...)`를 호출한다.
푸시 payload의 `data`에는 `type`, `targetType`, `targetId`를 담아 FE가 알림 클릭 시 대상 화면으로 이동할 수 있게 한다.

### 직접 해볼 것

- 인증서 승인 시 `CERTIFICATE_APPROVED` 알림이 생성되는 흐름 그리기
- 지원자가 스텝 공고에 지원했을 때 공고 작성자 ID를 어디서 가져오는지 추적하기
- 알림 목록 조회에서 다른 사용자의 알림을 읽지 못하게 막는 조건 작성하기
- 푸시 실패가 인증서 승인/지원 처리 트랜잭션을 실패시키면 안 되는 이유 설명하기

---

## 13. 채팅 서비스 설계와 구현 가이드

채팅은 **REST 저장/조회 + WebSocket 실시간 수신** 구조로 구현한다.
REST는 DB 저장, 히스토리 조회, 권한 검증의 기준이 되고, WebSocket은 새 메시지를 즉시 화면에 반영하는 전달 채널로만 사용한다.

### 공부할 것

- `ApplicationRecord`를 기준으로 지원자와 공고 작성자를 연결하는 방법
- 채팅방 참여자 권한 검증
- 메시지 저장과 마지막 메시지 갱신 트랜잭션
- WebSocket handshake에서 JWT access token 검증
- WebSocket 연결이 끊겼을 때 REST 조회로 메시지를 복구하는 흐름

### 추천 도메인 구조

```
chat/
├── controller/
│   ├── ChatRoomController.java
│   └── ChatMessageController.java
├── service/ChatService.java
├── repository/
│   ├── ChatRoomRepository.java
│   └── ChatMessageRepository.java
├── domain/model/
│   ├── ChatRoom.java
│   └── ChatMessage.java
├── websocket/ChatWebSocketHandler.java
├── dto/request/
│   ├── ChatRoomCreateRequest.java
│   └── ChatMessageSendRequest.java
└── dto/response/
    ├── ChatRoomDto.java
    ├── ChatRoomsResponse.java
    ├── ChatMessageDto.java
    └── ChatMessagesResponse.java
```

WebSocket 설정은 공통 설정으로 `common/config/WebSocketConfig.java`에 둔다.

### 1단계: 채팅방

채팅방은 `applicationRecordId`, `staffRecruitmentId`, `guestHousePostId` 중 하나를 기준으로 만든다.
`applicationRecordId` 기준이면 `ApplicationRecord.staffRecruitmentId`로 공고를 찾고, `StaffRecruitment.ownerId`를 사장님, `ApplicationRecord.userId`를 지원자로 저장한다.
`staffRecruitmentId` 또는 `guestHousePostId` 기준이면 게시글 작성자를 사장님, 현재 로그인 사용자를 사용자로 저장한다.

**ChatRoom 엔티티 필드 예시:**

| 필드 | 타입 | 설명 |
|------|------|------|
| `id` | Long | 채팅방 ID |
| `applicationRecordId` | Long | 지원 내역 ID |
| `staffRecruitmentId` | Long | 스텝 공고 ID |
| `guestHousePostId` | Long | 게스트하우스 게시글 ID |
| `ownerId` | Long | 공고 작성자 ID |
| `applicantId` | Long | 지원자 ID |
| `lastMessage` | String | 마지막 메시지 |
| `lastMessageAt` | LocalDateTime | 마지막 메시지 시각 |
| `createdAt` | LocalDateTime | 생성 시각 |
| `updatedAt` | LocalDateTime | 수정 시각 |

채팅방 생성 요청은 대상 ID 셋 중 하나만 허용한다. 같은 지원 내역/게시글/사용자 조합에 채팅방이 중복 생성되지 않게 repository에서 기존 방을 먼저 조회한다.

### 2단계: 메시지

메시지는 항상 DB에 먼저 저장한다.
저장에 성공하면 `ChatRoom.lastMessage`, `lastMessageAt`을 갱신하고 WebSocket으로 해당 방 참여자에게 전송한다.

**ChatMessage 엔티티 필드 예시:**

| 필드 | 타입 | 설명 |
|------|------|------|
| `id` | Long | 메시지 ID |
| `chatRoomId` | Long | 채팅방 ID |
| `senderId` | Long | 보낸 유저 ID |
| `content` | String | 메시지 내용 |
| `isRead` | Boolean | 상대방 읽음 여부 |
| `createdAt` | LocalDateTime | 생성 시각 |

수신자는 `ChatRoom`의 `ownerId`, `applicantId` 중 `senderId`가 아닌 사용자로 계산한다.

### 3단계: REST API

| Method | Endpoint | 설명 |
|--------|----------|------|
| `POST` | `/api/v1/chats/rooms` | 지원 내역/스텝 공고/게스트하우스 기준 채팅방 생성 또는 기존 방 반환 |
| `GET` | `/api/v1/chats/rooms` | 내가 참여 중인 채팅방 목록 조회 |
| `GET` | `/api/v1/chats/rooms/{roomId}/messages?pageNumber=0` | 채팅방 메시지 조회 |
| `POST` | `/api/v1/chats/rooms/{roomId}/messages` | 메시지 저장 후 WebSocket broadcast |
| `PATCH` | `/api/v1/chats/rooms/{roomId}/read` | 상대방이 보낸 메시지 읽음 처리 |

모든 API는 `@UserId Long userId`가 필요하다.
채팅방 참여자만 조회/전송/읽음 처리가 가능하므로 `ownerId == userId || applicantId == userId` 조건을 공통으로 검증한다.

### 4단계: WebSocket

WebSocket은 새 메시지를 실시간으로 전달하는 용도다.
메시지 전송 자체는 REST API가 담당하고, 서버가 DB 저장 후 WebSocket으로 broadcast한다.

권장 흐름:

1. FE가 채팅방 진입 시 REST로 기존 메시지를 조회한다.
2. FE가 `/ws/chats?token={accessToken}&roomId={roomId}`으로 WebSocket에 연결한다.
3. BE는 handshake 시 `TokenProcessor.parseAccessToken()`으로 사용자 ID를 검증한다.
4. 메시지 전송은 `POST /api/v1/chats/rooms/{roomId}/messages`로 처리한다.
5. BE는 저장된 메시지를 해당 채팅방 참여자 세션에 broadcast한다.
6. WebSocket이 끊기면 FE는 재연결하거나 REST 메시지 조회로 최신 상태를 복구한다.

### 5단계: 알림 연동

채팅 메시지 저장 시 상대방에게 `NotificationType.CHAT_MESSAGE_CREATED`, `NotificationTargetType.CHAT_ROOM` 알림을 생성한다.
상대방에게 활성 Expo Push Token이 있으면 같은 내용으로 OS 푸시도 발송한다.
상대방이 같은 채팅방에 WebSocket으로 접속 중이면 채팅 알림을 만들지 않는다.
상대방이 채팅방 밖에 있더라도 같은 채팅방/수신자 조합은 30초에 한 번만 알림을 만든다.
알림 설정에서 `pushEnabled=false`이면 인앱 알림은 저장하고 OS 푸시만 건너뛴다.
`chatPushEnabled=false`이면 사용자가 채팅 알림 자체를 끈 것으로 보고 채팅 인앱 알림 생성과 채팅 푸시 발송을 모두 건너뛴다.

### 직접 해볼 것

- `ApplicationRecord` 하나에서 채팅방 참여자 2명을 도출하는 흐름 그리기
- `ChatRoom.applicationRecordId` 중복 생성을 막는 repository 메서드 작성하기
- 채팅방 참여자가 아닌 사용자가 메시지 조회를 시도할 때 예외 처리하기
- REST 메시지 전송 후 WebSocket broadcast가 실패해도 DB 저장은 성공으로 남겨야 하는 이유 설명하기

---

## 좌표 계약

게스트하우스 게시글과 스텝 공고의 `location.coordinates`는 요청과 응답 모두 `[경도, 위도]` 순서다.
JTS `Point`는 `x=경도`, `y=위도`로 다루므로 저장 시 `Coordinate(longitude, latitude)`를 사용하고, 상세 응답은 `[point.getX(), point.getY()]`로 변환한다.

## 지도 목록 API와 연락처 모델

지도 목록 API는 상세 페이지에 들어가기 전 지도 마커/바텀시트에 필요한 최소 정보를 내려준다.
게스트하우스와 스텝 공고는 모두 좌표, 주소, 이미지, 연락처, `isWished`를 내려주지만 예약 링크 정책은 다르다.

### 코드에서 확인할 포인트

| 주제 | 코드 |
|------|------|
| 게스트하우스 지도 목록 API | `GuestHousePostController.getGuestHouseMapPosts()` |
| 게스트하우스 지도 응답 DTO | `GuestHouseMapPostDto` |
| 스텝 공고 지도 목록 API | `StaffRecruitmentController.getStaffRecruitmentMapPosts()` |
| 스텝 공고 지도 응답 DTO | `StaffRecruitmentMapPostDto` |
| 네이버 지도/주소 프록시 API | `map/controller/NaverMapController.java` |
| 네이버 API 호출 service | `map/service/NaverMapService.java` |
| 게스트하우스 연락처 값 객체 | `guestHousePost/domain/vo/Contact.java` |
| 스텝 공고 연락처 값 객체 | `staffrecruitment/domain/model/Contact.java` |

- `GET /api/v1/guest-houses/map`은 `reservationUrl`을 포함한다.
- `GET /api/v1/staff-recruitment/map`은 `reservationUrl`을 포함하지 않는다.
- `webSite`는 프론트에서 "블로그/웹사이트"로 표시하지만, 백엔드 필드명은 그대로 `webSite`를 유지한다.
- 지도 응답의 `address`는 도로명주소가 있으면 도로명주소, 없으면 지번주소를 사용한다.
- 지도 응답의 `coordinates`는 상세 응답과 동일하게 `[경도, 위도]` 순서다.
- `@UserId(required = false)`로 로그인/비로그인 모두 호출 가능하며, 로그인 사용자는 `isWished`가 사용자 기준으로 계산된다.
- `/api/v1/maps/local-search`, `/api/v1/maps/geocode`, `/api/v1/maps/reverse-geocode`는 프론트에 네이버 Secret을 노출하지 않기 위한 공개 프록시 API다.
- 네이버 설정이 비어 있으면 지도/주소 프록시 호출 시 도메인 예외를 반환하지만, 서버 부팅과 테스트 context load는 실패하지 않아야 한다.
- `local-search`는 검색 결과의 지오코딩을 병렬 처리하고 좌표 기준으로 중복을 제거한다.

### 직접 해볼 것

- 게스트하우스 `Contact`에는 왜 `reservationUrl`이 있고, 스텝 공고 `Contact`에는 왜 없는지 DTO와 도메인 모델 기준으로 설명하기
- 지도 목록 응답과 상세 응답에서 연락처 필드가 어디까지 같은지 비교하기
- 도로명주소가 빈 값일 때 `GuestHouseMapPostDto.getAddress()`와 `StaffRecruitmentMapPostDto.getAddress()`가 어떤 값을 반환하는지 확인하기
- `NaverMapService`에서 업스트림 네이버 API 오류를 그대로 클라이언트에 노출하지 않고 일반화된 에러로 감싸는 이유 설명하기
- `EXPO_PUBLIC_` 프론트 환경변수에 Secret을 넣는 방식과 백엔드 프록시 방식의 보안 차이 설명하기

---

## 리뷰 도메인 학습 포인트

게스트하우스 리뷰와 스텝 공고 리뷰는 별도 테이블로 나누지 않고 `review.targetType`과 대상 ID 컬럼으로 구분한다.
같은 사용자와 같은 대상 조합에는 `ACTIVE` 리뷰 1개만 허용하고, 삭제는 물리 삭제가 아니라 `Review.status = DELETED`로 처리한다.

### 코드에서 확인할 포인트

| 주제 | 코드 |
|------|------|
| 리뷰 작성/조회/요약 API | `src/main/java/guesthouse/review/controller/ReviewController.java` |
| 리뷰 권한/중복/별점 검증 | `src/main/java/guesthouse/review/service/ReviewService.java` |
| 리뷰 대상/별점 저장 | `src/main/java/guesthouse/review/domain/model/Review.java` |
| 리뷰 이미지 저장 | `src/main/java/guesthouse/review/domain/model/ReviewImage.java` |

- 별점은 `0.5~5.0` 범위의 `0.5` 단위만 허용한다.
- DB에는 `decimal(2,1)`로 저장하므로 엔티티는 `double`이 아니라 `BigDecimal`로 둔다.
- Hibernate `ddl-auto: update` 환경에서 엔티티 타입이 `double`이면 DB 컬럼을 다시 `double`로 바꿀 수 있다. 정밀도가 중요한 값은 엔티티 타입과 컬럼 정의를 함께 맞춘다.
- 스텝 공고 리뷰는 `ApplicationRecord.status = 합격`인 사용자만 작성 가능하다.
- 리뷰 요약 응답의 `canWriteReview`는 FE가 버튼을 눌러본 뒤 실패하게 하지 않고, 상세 화면에서 먼저 작성 가능 여부를 보여주기 위한 필드다.

### 직접 해볼 것

- `ReviewService.createStaffRecruitmentReview()`에서 합격자 검증, 중복 검증, 저장 순서를 따라가기
- `ReviewSummaryResponse.canWriteReview`가 게스트하우스와 스텝 공고에서 다르게 계산되는 이유 설명하기
- `rating = 4.25` 요청이 왜 거절되어야 하는지 검증 조건으로 설명하기

---

## 추천 학습 순서

1. Controller → Service → Repository 요청 흐름 읽기
2. JWT와 `@UserId` 인증 흐름 이해
3. 사장님/운영자 권한 모델 이해
4. JPA 트랜잭션과 전체 교체형 수정 API 이해
5. Querydsl 필터 검색 이해
6. 예외 처리와 Swagger 문서화 보강
7. Docker/CI/CD로 운영 반영 흐름 확인
8. 알림 도메인을 인앱 알림부터 설계하고 푸시로 확장
9. 채팅 도메인을 REST 저장/조회와 WebSocket 실시간 수신으로 확장
10. 리뷰 도메인의 대상 확장, 0.5점 검증, 작성권한 요약 응답 이해
# 이전 백엔드 학습 자료

> 현재 기능 설명이 아니라 통합 전 학습 원문이다. 코드 예시·상대 링크는 작성 당시 기준이다. 새 학습 안내는 루트 STUDY_GUIDE.md를 따른다.

코드를 읽는 순서와 개념을 설명하는 학습 자료다. API 경로·현재 구현 상태는 [ARCHITECTURE.md](ARCHITECTURE.md)와 [API 가이드](docs/API_GUIDE.md)를 우선한다.
향후 계획은 [로드맵](docs/ROADMAP.md), 과거 작업 과정은 archive에서 관리한다.
