# 데이터 관계와 서버 구조

이 문서는 현재 Java 매핑과 서비스 코드를 기준으로 정리했다. ERD의 선은 **업무상 참조 관계**를 뜻한다.
대부분의 엔티티는 JPA 연관관계 대신 `Long ...Id`를 보관하므로, 선이 있다고 해서 DB 외래 키나 cascade 삭제가 설정된 것은 아니다.
운영 DB의 실제 제약 조건은 배포된 스키마와 수동 SQL을 함께 확인해야 한다.

## 전체 연결

```mermaid
flowchart LR
    App[Expo 앱] --> Nginx[nginx]
    Nginx --> API[Spring Boot REST API]
    Nginx --> WS[채팅 WebSocket]
    Nginx --> Files[이미지와 인증 서류 볼륨]
    API --> DB[(MySQL)]
    API --> Files
    API --> RAG[FastAPI RAG]
    API --> ReviewAI[리뷰 분석 AI]
    RAG --> Chroma[(Chroma)]
    RAG --> Gemini[Gemini]
    RAG -->|최신 숙소와 공고 조회| API
    API --> OAuth[Google Kakao Apple]
    API --> Expo[Expo Push]
    API --> Naver[네이버 장소와 좌표 API]
```

앱의 AI 요청은 Spring을 거친다. RAG는 검색 후보를 고르되 가격·주소 등 답변에 사용할 정보는 최신 백엔드 데이터로 확인한다.
파일 자체는 MySQL에 넣지 않고 URL만 저장하며 nginx가 공유 볼륨을 제공한다.

## 코드 안에서 요청이 이동하는 경로

```mermaid
flowchart TD
    Request[HTTP 요청] --> Resolver[UserIdResolver: JWT와 회원 확인]
    Resolver --> Controller[Controller: 입력과 응답]
    Controller --> Service[Service: 소유권과 업무 규칙]
    Service --> Repository[Repository: 조회와 저장]
    Repository --> Entity[Entity와 MySQL]
    Service --> External[OAuth AI 지도 푸시 호출]
    Service --> Events[커밋 이후 이벤트와 파일 정리 큐]
    Errors[예외] --> Handler[GlobalExceptionHandler]
    Handler --> Response[오류 응답]
```

UserId 인자가 없는 공개 요청은 JWT 해석이 필요하지 않다. 선택 인증 요청은 토큰이 없으면 비로그인으로 처리한다.
서비스는 로그인 여부와 별도로 게시글 소유권·사장님 인증·운영자 권한 등을 검사한다.
`ResponseStatusException`은 도메인 공통 오류 DTO와 다른 본문을 반환할 수 있다.

## 회원·지원·인증

```mermaid
erDiagram
    uuser ||..o{ oauth2account : user_id
    uuser ||..o| application : user_id
    uuser ||..o{ certificate : user_id
    uuser ||..o{ application_record : user_id
    staff_recruitment ||..o{ application_record : staff_recruitment_id
    application_record ||..o{ question_answer : application_record_id
    application ||..o{ available_day_of_week : application_id
    application ||..o{ style : application_id
    uuser {
        bigint id PK
        string name
        string phone_number
        string profile_image_url
        string role
    }
    oauth2account {
        bigint id PK
        bigint user_id
        string provider
        string social_id
        text apple_refresh_token
    }
    application {
        bigint id PK
        bigint user_id
        date available_start_date
        text self_introduction
        string image_url
    }
    application_record {
        bigint id PK
        bigint user_id
        bigint staff_recruitment_id
        text application_snap_shot
        string status
    }
```

- 회원 권한의 `운영자`와 사장님 인증은 다르다. 사장님 여부는 승인된 certificate로 판단한다.
- oauth2account의 `(provider, social_id)`는 유일하다. 같은 이메일이어도 Google·Apple 계정을 자동 합치지 않는다.
- application은 현재 지원서이고 application_record는 제출 당시 지원서·공고의 스냅샷이다.
- question_answer는 공고의 현재 질문이 아니라 제출 시점의 질문과 답변을 보관한다.
- `available_day_of_week`, `style`은 Application의 ElementCollection 저장 테이블이다.

## 숙소·공고·리뷰

```mermaid
erDiagram
    uuser ||..o{ guest_house_post : owner_id
    uuser ||..o{ staff_recruitment : owner_id
    guest_house_post ||..o{ room : guest_house_post_id
    room ||..o{ room_image : room_id
    guest_house_post ||..o{ party : guest_house_post_id
    party ||..o{ party_image : party_id
    guest_house_post ||..o{ amenity : guest_house_post_id
    guest_house_post ||..o{ guest_house_post_image : guest_house_post_id
    guest_house_post ||..o{ mood : guest_house_post_id
    party ||..o{ weekly_day : party_id
    staff_recruitment ||..o{ staff_recruitment_image : staff_recruitment_id
    staff_recruitment ||..o{ staff_recruitment_job : staff_recruitment_id
    staff_recruitment ||..o{ staff_recruitment_question : staff_recruitment_id
    uuser ||..o{ wish : user_id
    guest_house_post |o..o{ wish : guest_house_post_id
    staff_recruitment |o..o{ wish : staff_recruitment_id
    uuser ||..o{ review : user_id
    guest_house_post |o..o{ review : guest_house_post_id
    staff_recruitment |o..o{ review : staff_recruitment_id
    review ||..o{ review_image : review_id
    guest_house_post ||..o| review_analysis_cache : guest_house_post_id
```

review와 wish는 숙소·공고 두 종류의 대상을 지원한다. 두 대상 ID를 각각 독립적인 필수 외래 키로 해석하면 안 된다.
리뷰 분석 캐시는 원본 리뷰를 대신하지 않는다. sourceFingerprint와 분석 시각을 보고 재사용 여부를 판단한다.
숙소의 contact, 회원의 personalInfo 같은 Embedded 값은 별도 테이블이 아니라 소유 엔티티의 컬럼에 저장된다.
`mood`와 `weekly_day`도 별도 엔티티가 아닌 컬렉션 저장 테이블이다.

## 채팅·알림·AI 대화

```mermaid
erDiagram
    uuser ||..o{ chat_room : owner_id_or_applicant_id
    application_record |o..o| chat_room : application_record_id
    guest_house_post |o..o{ chat_room : guest_house_post_id
    staff_recruitment |o..o{ chat_room : staff_recruitment_id
    chat_room ||..o{ chat_message : chat_room_id
    uuser ||..o{ chat_message : sender_id
    uuser ||..o{ notification : receiver_id
    uuser ||..o{ push_token : user_id
    uuser ||..o| notification_setting : user_id
    uuser ||..o{ ai_conversation : user_id
    ai_conversation ||..o{ ai_conversation_message : conversation_id
```

채팅방에는 사장님과 지원자 두 회원 ID가 들어간다. 같은 uuser를 두 역할로 참조하는 것이며 회원 테이블이 두 개인 것은 아니다.
메시지는 REST에서 저장하고 WebSocket으로 전달한다. WebSocket이 끊겼을 때는 REST 이력으로 복구한다.
AI의 sessionId는 공개 대화 식별자이고, ai_conversation.id는 내부 DB 식별자다. 비로그인 대화는 DB에 저장하지 않는다.
Chroma와 RAG 메모리 세션은 이 MySQL ERD에 포함되지 않는다.
로그인 대화는 소유권을 확인한 `ai_conversation.context_json`만 복원에 사용한다.
RAG의 `stateless` 모드로 처리하며 AI 메모리에 저장하지 않는다. 익명 메모리와 같은 세션 ID를 사용해도 문맥이 섞이지 않는다.
답변 저장과 대화 삭제는 같은 대화 행의 잠금으로 순서를 정하며, 추론 중 삭제된 대화는 다시 만들지 않는다.

## 탈퇴와 파일 삭제

```mermaid
sequenceDiagram
    participant App as 앱
    participant API as 탈퇴 서비스
    participant Apple as Apple
    participant DB as MySQL
    participant Worker as 파일 정리 작업
    participant Disk as 업로드 볼륨
    App->>API: DELETE /api/v1/user + JWT
    opt Apple 계정
        API->>Apple: refresh token 철회
        Apple-->>API: 성공 또는 실패
    end
    Note over API,DB: 철회 실패 시 계정 삭제를 진행하지 않음
    API->>DB: 파일 URL 큐 저장 및 회원 관련 데이터 삭제
    DB-->>API: 커밋
    API-->>App: 204
    Worker->>DB: 커밋된 withdrawal_file_deletion 조회
    Worker->>DB: 다른 레코드의 파일 참조 확인
    Worker->>Disk: 안전한 경로의 파일 삭제
    Worker->>DB: 완료된 큐 항목 제거
```

withdrawal_file_deletion은 회원 테이블과 외래 키로 연결하지 않는다. 회원이 삭제된 뒤에도 작업이 남아야 하기 때문이다.
AI 대화 삭제도 이 파일 큐를 사용한다. 대화·메시지 삭제와 파일 URL 등록을 같은 트랜잭션에서 처리하고,
커밋 후 즉시 파일 정리를 시도한다. 파일 오류 시 큐를 유지해 기본 60초 주기로 재시도한다.
DB 삭제가 롤백되면 파일 정리 이벤트도 실행하지 않는다.
파일 시스템 오류는 재시도하며, 다른 데이터가 참조하는 파일은 보존한다. 소유자를 모르는 구형 미제출 서류와 백업은 별도 정리가 필요하다.
Apple API와 DB는 분산 트랜잭션이 아니므로 Apple 철회와 DB 커밋을 하나의 원자적 작업으로 보장하지는 않는다.

## 범위와 확인할 곳

이 ERD는 소스에서 확인한 주요 관계와 핵심 필드를 보여준다. 모든 컬럼·인덱스·운영 DB 변경 이력을 복제한 문서는 아니다.

- 전체 엔티티 필드 목록: [데이터 사전](ENTITY_REFERENCE.md)
- 요청·응답과 호출 예시: [API 가이드](API_GUIDE.md), 실행 중인 `/v3/api-docs`
- 파일별 위치: [소스 색인](SOURCE_REFERENCE.md)
- 세부 업무 규칙과 환경 구성: [기존 아키텍처 문서](../ARCHITECTURE.md)
- 실제 DB 컬럼 변경: `src/main/resources/db/manual/*.sql`
