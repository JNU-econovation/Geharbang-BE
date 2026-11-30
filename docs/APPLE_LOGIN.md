# Apple 로그인과 탈퇴의 현재 상태

2026-11-30 기준 서버 구현·배포와 DB·암호화 키 설정은 완료했다. 새 iOS 빌드 배포와 Apple 실계정 검증은 남아 있다.
서버가 준비됐다는 이유로 현재 스토어 앱에 버튼이 표시된다고 가정하지 않는다.

## 로그인

iOS에서 `expo-apple-authentication`으로 인증한다. Android·웹은 Google·카카오만 제공한다.
앱은 매번 raw nonce를 만들고 Apple에는 SHA-256, 서버에는 원본 nonce를 전달한다.
서버는 Apple 서명·issuer·audience·nonce와 인증 코드 교환 결과의 subject를 확인한 뒤 자체 JWT를 발급한다.
이메일이 같아도 인증 제공자가 다른 계정을 자동 병합하지 않는다.

요청·응답 예시는 [API 가이드](API_GUIDE.md#apple-로그인)가 기준이다.

## 운영 설정

- `APPLE_TEAM_ID`, `APPLE_KEY_ID`, `APPLE_CLIENT_ID`: Apple Developer의 앱·키와 일치해야 한다.
- `APPLE_PRIVATE_KEY` 또는 `APPLE_PRIVATE_KEY_PATH`: ES256 client secret을 만들 때 사용할 .p8 키다.
- `APPLE_TOKEN_ENCRYPTION_KEY`: 별도의 Base64 32바이트 AES 키다. 기존 토큰 복호화가 필요하므로 임의로 바꾸지 않는다.
- DB 변경은 `20260916_add_apple_login.sql`, `20261130_apple_refresh_token.sql`, `20261130_withdrawal_file_cleanup.sql`을 참고한다. 적용 여부 확인 없이 재실행하지 않는다.

키 값과 실제 인증 토큰을 문서·로그·Git에 남기지 않는다.

## 탈퇴

Apple refresh token은 AES-256-GCM으로 저장한다. 본인 JWT의 `DELETE /api/v1/user`가 먼저 Apple `/auth/revoke`를 호출한다.
실패하면 계정 삭제를 진행하지 않는다. 토큰 저장 이전의 계정은 Apple 재로그인이 필요할 수 있다.
DB 삭제가 커밋되면 파일 정리 큐를 처리한다. 공유 파일·소유자가 없는 구형 서류·백업까지 즉시 모두 삭제하는 것은 아니다.

## 확인 결과와 남은 검증

확인 완료: 서버 테스트, 운영 설정 유무, DB 컬럼, 일반 테스트 계정의 실제 탈퇴·파일 삭제.
미확인: Apple Developer capability의 최종 상태, 실제 iPhone에서 신규 가입·재로그인·취소·철회·재가입.
새 iOS 빌드를 설치한 뒤 테스트 Apple 계정으로 이 흐름을 확인하고 출시 여부를 결정한다.
