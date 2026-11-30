# 백엔드 코드를 읽는 순서

1. [README](README.md)에서 로컬 실행·환경 설정을 준비한다.
2. [현재 구조](ARCHITECTURE.md)와 [ERD](docs/DATA_AND_ARCHITECTURE.md)를 읽고 지원서와 제출 스냅샷, 역할과 사장님 인증을 구분한다.
3. `common/annotation/resolver/UserIdResolver.java` → `oauth2/service/TokenProcessor.java`에서 인증 인자와 토큰을 확인한다.
4. `guestHousePost/controller/GuestHousePostController.java` → `service/GuestHousePostService.java` → repository 순서로 검색 요청을 따라간다.
5. `application`과 `application_record`에서 현재 지원서 저장과 공고 지원 시점 스냅샷을 비교한다.
6. `chat`에서 REST 메시지 저장 후 WebSocket 전달 흐름을 확인한다.
7. `ai/AiChatService.java`에서 외부 RAG 호출과 로그인 대화 저장, 인덱스 이벤트를 구분한다.
8. `user/service/AccountWithdrawalService.java`와 `WithdrawalFileCleanup.java`에서 DB 트랜잭션과 외부 부작용의 경계를 확인한다.
9. `./gradlew test`로 도메인·탈퇴·파일 정리·OpenAPI 계약을 검증한다.

전체 파일은 [소스 색인](docs/SOURCE_REFERENCE.md), 필드는 [데이터 사전](docs/ENTITY_REFERENCE.md), API 호출은 [사용 예시](docs/API_GUIDE.md)를 참고한다.
과거의 긴 코드 해설은 [보관된 학습 자료](archive/2026-11-30/STUDY_GUIDE_PRE_CONSOLIDATION.md)에 남겼다. 현재 계약보다 우선하지 않는다.
