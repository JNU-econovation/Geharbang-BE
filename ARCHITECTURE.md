# 백엔드 현재 구조

기준: 2026-11-30. 구현된 동작만 설명하며 향후 기능은 [로드맵](docs/ROADMAP.md)으로 분리한다.

## 구성

Java 21·Spring Boot 3.5.6의 모듈형 모놀리스다. MySQL에 업무 데이터를 저장하고 nginx 뒤에서 REST와 채팅 WebSocket을 제공한다.
앱의 AI 요청은 Spring을 거쳐 별도 FastAPI RAG로 전달한다. 리뷰 분석 AI는 별도 내부 서비스다.

| 책임 | 코드 |
|---|---|
| 숙소·객실·파티 | `guestHousePost` |
| 스텝 공고·업무·질문 | `staffrecruitment` |
| 현재 지원서·제출 스냅샷 | `application`, `application_record` |
| 소셜 인증·JWT·회원 탈퇴 | `oauth2`, `user` |
| 사장님 인증·찜·리뷰 | `certificate`, `wish`, `review` |
| 채팅·알림 | `chat`, `notification` |
| AI 대화·이미지·인덱스 동기화 | `ai` |
| 지도 API·공통 설정 | `map`, `common` |

## 요청과 인증

Controller → Service → Repository 순서로 요청을 처리한다. DTO는 HTTP 계약, Entity는 영속 상태를 표현한다.
`@UserId`는 JWT를 읽고 실제 회원이 존재하는지 검사한다. `required=false`는 토큰 없는 요청을 허용한다.
사장님 인증·운영자·게시글 소유권·채팅방 참여 권한은 서비스가 추가로 확인한다.

Google·카카오는 브라우저 인증 후 앱 딥링크로 이동한다. Apple은 iOS credential을 검증해 JWT를 JSON으로 반환한다.
앱 세션은 access token을 사용하며, 자체 refresh token 재발급 API는 없다. Apple refresh token은 탈퇴 시 연결 해제용으로 암호화 저장한다.
두 종류의 refresh token을 혼동하지 않는다. [Apple 로그인·탈퇴](docs/APPLE_LOGIN.md)를 참고한다.

## 데이터와 외부 작업

대부분의 관계는 JPA 연관 객체 대신 ID로 연결한다. 서비스의 삭제 순서가 중요하며 DB cascade를 가정하지 않는다.
지원서는 현재 입력이고 지원 내역은 제출 당시 스냅샷이다. 채팅 메시지는 DB에 저장한 뒤 WebSocket으로 전달한다.
파일은 로컬 공유 볼륨에 두고 DB에는 URL을 저장한다.

AI 대화는 로그인 회원만 DB에 저장한다. 숙소·공고 변경은 커밋 후 인덱스 동기화 이벤트로 전달하며,
RAG의 주기적 정합성 복구가 누락된 인덱스를 보완한다. RAG 검색·인덱스 구현은 AI 저장소 문서에서 관리한다.

탈퇴는 Apple 철회 후 DB 데이터를 삭제한다. 파일 정리 큐는 같은 트랜잭션에 저장하고 커밋 후 처리한다.
테스트 계정의 탈퇴·파일 삭제는 검증했으며 Apple 실계정 철회는 실기기 검증이 남아 있다.

## 문서별 기준

- [실행·환경 설정](README.md): 실행 명령과 필수 설정
- [API 가이드](docs/API_GUIDE.md), `/v3/api-docs`: HTTP 계약과 호출 예시
- [ERD·처리 흐름](docs/DATA_AND_ARCHITECTURE.md): 업무 관계와 부작용
- [데이터 사전](docs/ENTITY_REFERENCE.md): 엔티티 필드
- [소스 색인](docs/SOURCE_REFERENCE.md): 파일과 주요 메서드 위치
- [전체 시스템](docs/SYSTEM_OVERVIEW.md): 저장소·인프라 연결
- [학습 안내](STUDY_GUIDE.md): 코드를 읽는 순서. 현재 API는 Swagger가 기준
- [과거 기록](archive/README.md): 이전 설계·작업 원문

필드·경로·운영 주소를 여러 문서에 복제하지 않는다. 다른 문서는 해당 기준 문서로 연결한다.
