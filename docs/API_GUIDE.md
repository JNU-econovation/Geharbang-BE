# Swagger 사용 및 API 호출 예시

## 실행과 접속

Java 21·MySQL과 `.env`를 준비한 뒤 `./gradlew bootRun`으로 실행한다.
프로필 설정은 `application-local.yml`, `application-dev.yml`을 확인한다.

- Swagger UI: `/swagger-ui/index.html`
- OpenAPI JSON: `/v3/api-docs`
- 기본 운영 주소: `https://geharbang.org`

Swagger의 예시는 구조 확인용 가상 값이다. 실제 존재하는 게시글 ID와 유효한 토큰으로 교체해야 한다.
Swagger의 Try it out은 실제 API를 호출한다. 탈퇴·삭제·등록은 반드시 테스트 계정으로 실행한다.

## 인증 구분

| 표시 | 사용 방법 |
|---|---|
| 공개 | JWT 없이 호출 |
| 선택 인증 | 비로그인 호출 가능. JWT가 있으면 본인 찜 등 개인화 정보 포함 |
| 필수 인증 | Authorize에 access token 입력. `Bearer ` 접두사는 Swagger가 자동 추가 |
| 내부 AI | `X-AI-Data-Key` 헤더 필요. 앱에서 직접 사용하지 않음 |

`@UserId`는 서버가 JWT에서 추출한다. 클라이언트가 userId 쿼리를 임의로 지정하지 않는다.
사장님·운영자·리뷰 작성자·채팅 참여자 등 업무 권한은 각 서비스가 추가 검증한다.

## 숙소 검색

```bash
curl --get 'https://geharbang.org/api/v1/guest-houses' \
  --data-urlencode 'region=애월' \
  --data-urlencode 'highestRoomPrice=30000' \
  --data-urlencode 'pageNumber=0'
```

pageNumber는 0부터 시작하며 숙소·스텝 목록은 페이지당 10개다.
여러 지역이나 필터 값은 같은 파라미터를 반복하여 전달한다. enum은 Swagger의 허용값을 그대로 사용한다.

## AI 질문과 후속 질문

```bash
curl 'https://geharbang.org/api/v1/ai/chat' \
  -H 'Content-Type: application/json' \
  -d '{"message":"애월에서 한 달 일할 스텝 공고를 추천해줘"}'
```

응답 형식 예시:

```json
{
  "sessionId": "11111111-1111-4111-8111-111111111111",
  "answer": "조건에 맞는 공고를 찾아 안내해 드릴게요.",
  "domain": "staff_step",
  "confidence": 0.95
}
```

후속 질문은 **실제 이전 응답의** sessionId를 전달한다.

```json
{
  "message": "그 공고의 근무 시간도 알려줘",
  "sessionId": "11111111-1111-4111-8111-111111111111"
}
```

로그인 JWT를 첨부한 대화만 DB에 저장된다. `GET /api/v1/ai/conversations`로 목록을,
`GET /api/v1/ai/conversations/{sessionId}`로 본인 대화를 복원한다.
로그인 질문은 백엔드가 소유권을 확인한 DB 문맥을 매번 전달하며 RAG 메모리에 저장하지 않는다.
익명 질문은 별도 메모리 문맥을 사용하므로 같은 세션 ID를 보내도 로그인 문맥을 읽거나 덮어쓸 수 없다.

`DELETE /api/v1/ai/conversations/{sessionId}`는 대화·메시지 삭제와 첨부 파일 삭제 작업을 함께 커밋한다.
커밋 후 파일 정리를 즉시 시도하며, 파일 오류가 나면 영구 큐에 남겨 기본 60초 주기로 재시도한다.
다른 기록이 참조하는 파일과 외부 URL·안전하지 않은 경로는 삭제하지 않는다. DB 삭제가 롤백되면 파일도 보존한다.
삭제 도중 실행 중이던 후속 질문은 저장 직전에 대화가 사라졌는지 확인하며, 삭제된 대화를 다시 만들지 않는다.
로그인 문맥은 AI 메모리에 남지 않는다. `DELETE /api/v1/ai/chat/{sessionId}`는 익명 메모리 초기화 API다.

AI 채팅은 추론 대기 5초를 초과하면 `503`, `Retry-After: 5`와 함께 다음 본문을 반환한다.
텍스트·이미지 질문 모두 같은 형식이며, 이 경우 대화와 업로드 파일을 저장하지 않는다.

```json
{
  "errorCode": "AI_BUSY",
  "errorMessage": "AI 요청이 많아 잠시 기다려 주세요. 잠시 후 다시 시도할 수 있어요.",
  "retryAfterSeconds": 5
}
```

앱은 `AI_BUSY`에만 5초와 짧은 무작위 지연 후 한 번 재시도한다.
타임아웃·일반 503은 처리 여부를 알 수 없으므로 자동 재전송하지 않는다.

## 이미지 업로드


```bash
curl 'https://geharbang.org/api/v1/application/images' \
  -H 'Authorization: Bearer REPLACE_WITH_ACCESS_TOKEN' \
  -F 'image=@/absolute/path/test.png'
```

응답의 imageUrl을 지원서·프로필·게시글에 연결한다. 여러 장 업로드는 `POST /api/v1/images`의 images 필드를 반복한다.

AI 이미지 질문은 다음과 같다. 일반 이미지 업로드와는 다른 API이며 최대 5MB의 JPEG·PNG·WebP·HEIC/HEIF를 허용한다.

```bash
curl 'https://geharbang.org/api/v1/ai/chat/image' \
  -F 'message=이 사진의 분위기에 어울리는 제주 여행지를 알려줘' \
  -F 'image=@/absolute/path/test.png'
```

## Apple 로그인

`POST /api/v1/oauth/apple/login`에는 실제 iOS 인증으로 받은 일회용 값을 사용한다.

```json
{
  "identityToken": "REPLACE_WITH_APPLE_ID_TOKEN",
  "authorizationCode": "REPLACE_WITH_ONE_TIME_AUTHORIZATION_CODE",
  "rawNonce": "0123456789abcdef0123456789abcdef0123456789abcdef0123456789abcdef",
  "givenName": "길동",
  "familyName": "홍"
}
```

앱에서 생성한 원본 rawNonce는 서버로 보내고, Apple 요청에는 그 SHA-256을 보낸다.
Apple이 이름을 재전송하지 않는 재로그인에서는 givenName·familyName을 생략할 수 있다.
예시 토큰은 동작하지 않는다. Google·카카오의 callback은 인증 제공자가 보낸 code를 교환하고 앱으로 302 이동한다.

## 회원 탈퇴

`DELETE /api/v1/user`는 본인 JWT로만 호출한다. 성공은 `204 No Content`다.
계정·공고·숙소·지원서·대화 등의 삭제는 복구할 수 없으므로 일반 계정으로 문서 예시를 실행하지 않는다.

| 상태 | 의미 |
|---|---|
| 204 | 탈퇴 완료, 응답 본문 없음 |
| 401 | JWT 누락·잘못된 토큰 |
| 409 | 구형 Apple 계정의 refresh token 없음. Apple 재로그인 필요 |
| 503 | Apple 철회 또는 서버 암호화 설정 문제. 계정 보존 |

Apple 철회가 성공한 뒤 DB를 삭제한다. 파일 정리는 DB 커밋 이후 큐에서 기본 60초 주기로 실행하며,
공유 참조·안전하지 않은 경로·소유자가 없는 구형 미제출 서류는 자동 삭제 대상에서 제외한다.

## 오류 응답

도메인 예외와 요청 바인딩 오류는 다음 필드를 사용한다.

```json
{
  "errorCode": "BAD_REQUEST",
  "errorMessage": "잘못된 요청입니다."
}
```

이름이 비슷한 오류라도 HTTP 상태는 도메인 ErrorCode 선언이 기준이다.
`ResponseStatusException` 등 Spring 기본 예외는 이 공통 DTO와 다른 본문을 반환할 수 있다.
404를 받았을 때도 항상 위 형태라고 가정하지 않는다.

## 소스와 명세 검증

- [파일별 소스 안내](SOURCE_REFERENCE.md)
- `./gradlew test`: 전체 테스트와 실제 `/v3/api-docs` 생성 검증
- `ApiDocumentationTest`: 공개·선택·필수 인증, AI 예시, 탈퇴 상태 코드와 오류 필드 검증

스키마 기반 예시는 필드 구조를 보여주며 실제 가입·게시글 생성이 가능한 완성된 업무 시나리오를 보장하지 않는다.
새 API는 구체적인 Operation 설명과 필드 검증·Schema 예시를 함께 추가하고 테스트로 명세를 확인한다.
