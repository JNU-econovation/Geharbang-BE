# Geharbang-BE

## API·소스 문서

- [현재 백엔드 구조](ARCHITECTURE.md), [전체 시스템 연결](docs/SYSTEM_OVERVIEW.md)
- [Apple 로그인·탈퇴 상태](docs/APPLE_LOGIN.md), [남은 작업](docs/ROADMAP.md)
- [학습 안내](STUDY_GUIDE.md), [과거 기록](archive/README.md)

- [Swagger 사용법과 실제 호출 예시](docs/API_GUIDE.md)
- [운영 Java 파일별 역할·진입점 색인](docs/SOURCE_REFERENCE.md)
- [ERD·전체 구조·탈퇴 처리 흐름](docs/DATA_AND_ARCHITECTURE.md)
- [전체 엔티티 필드 목록](docs/ENTITY_REFERENCE.md)
- 실행 후 Swagger UI: `/swagger-ui/index.html`, OpenAPI JSON: `/v3/api-docs`
- 인증 필수·선택 여부와 내부 AI 키 요구사항은 각 API 설명을 따른다.

게하르방 서비스의 Spring Boot API 서버다. 게스트하우스·스텝 공고·지원·리뷰·
채팅 기능과 함께 RAG 서버를 연결하는 AI 채팅 게이트웨이를 제공한다.

## 로컬 실행

Java 21과 MySQL을 준비하고 `.env`에 필요한 환경변수를 설정한다.

```env
DB_URL=jdbc:mysql://localhost:3306/geharbang
DB_USERNAME=
DB_PASSWORD=
GEHARBANG_AI_BASE_URL=http://localhost:8001
AI_DATA_KEY=
IMAGE_DIRECTORY_PATH=
CERTIFICATE_DIRECTORY_PATH=
```

OAuth2와 JWT 관련 값은 `src/main/resources/application.yml`의 환경변수 목록을
함께 확인한다. `.env`는 저장소에 커밋하지 않는다.

```bash
./gradlew bootRun
```

전체 테스트:

```bash
./gradlew test
```

## AI 챗봇 연동

- 앱은 Spring의 `/api/v1/ai/*`만 호출하고 Spring이 내부 RAG 서버로 요청을 전달한다.
- 비로그인 채팅은 저장하지 않으며, 로그인 사용자의 메시지와 RAG 문맥은 DB에 저장한다.
- 이미지 질문은 5MB 이하 JPEG, PNG, WebP, HEIC/HEIF만 허용한다. MIME 문자열과 실제 파일 시그니처를 모두 검증한다.
- `AI_DATA_KEY`는 게스트하우스·스텝 공고 인덱스 동기화용이며 RAG 서버와 동일해야 한다.

주요 API:

| Method | Endpoint | 인증 | 설명 |
|--------|----------|------|------|
| POST | `/api/v1/ai/chat` | 선택 | 텍스트 질문 전송 |
| POST | `/api/v1/ai/chat/image` | 선택 | 이미지와 질문 전송 |
| GET | `/api/v1/ai/conversations` | 필요 | 내 대화 목록 조회 |
| GET | `/api/v1/ai/conversations/{sessionId}` | 필요 | 대화와 메시지 조회 |
| DELETE | `/api/v1/ai/conversations/{sessionId}` | 필요 | 내 대화 삭제 |

로그인 대화 저장 기능을 운영 DB에 적용하기 전에 다음 SQL을 실행한다.

```text
src/main/resources/db/manual/20260722_create_ai_conversation_history.sql
```

상세 구조와 전체 API는 `ARCHITECTURE.md`를 참고한다.

## Apple 로그인과 회원 탈퇴

- `APPLE_TOKEN_ENCRYPTION_KEY`: Base64로 인코딩한 임의의 32바이트 AES 키를 운영 비밀 저장소에 등록한다. Apple `.p8` 키와 별개이며, 기존 토큰 복호화를 위해 안정적으로 보관한다.
- 운영 DB에 `src/main/resources/db/manual/20261130_apple_refresh_token.sql`을 한 번 적용한다. 이미 자동 스키마 갱신으로 컬럼이 생성됐다면 중복 실행하지 않는다.
- Apple 로그인 시 refresh token을 AES-256-GCM으로 암호화해 저장한다. 키 설정이 없으면 Apple 로그인은 실패하며 평문으로 저장하지 않는다.
- 인증된 `DELETE /api/v1/user`는 본인 계정만 탈퇴시킨다. Apple 계정은 `/auth/revoke` 성공 후 계정과 DB의 숙소·공고·리뷰·지원서·채팅·AI 대화·알림 정보를 삭제한다. 실패하면 계정을 보존한다.
- 토큰 저장 이전의 Apple 계정은 Apple로 다시 로그인한 뒤 탈퇴해야 한다.
- 탈퇴 트랜잭션에 파일 삭제 작업을 저장하고 커밋 이후 기본 60초 주기로 파일을 정리한다. 파일 삭제 실패는 재시도하며 다른 DB 레코드가 참조하는 파일은 보존한다. 대상은 사용자 ID를 포함하는 이미지 파일, 제출된 인증 서류 및 새 형식의 미제출 인증 서류다. 구형 미제출 인증 서류는 소유자를 확인할 수 없어 자동 삭제하지 않는다. 백업은 별도 보존 정책을 따른다.
- 배포 전에 `src/main/resources/db/manual/20261130_withdrawal_file_cleanup.sql`로 파일 정리 큐 테이블을 준비한다. 이미 자동 생성됐다면 생략한다. 실계정 삭제 검증은 테스트 계정으로 수행한다.
