# Apple 로그인 구현 계획

> 과거 계획 원문이다. 완료 여부는 갱신하지 않고 보존한다. 현재 상태는 docs/APPLE_LOGIN.md와 docs/ROADMAP.md를 확인한다. 아래 상대 링크는 이동 전 작업 폴더 기준이다.

> 작성일: 2026-09-16
> 상태: 핵심 코드 구현 완료, 운영 비밀값 등록·실기기 검증·회원 탈퇴 연동 대기
> 대상: `Geharbang-FE`, `Geharbang-BE`, Apple Developer 설정
> 원칙: Apple 로그인은 iOS에서만 제공한다. Android와 Web은 기존 Google·카카오 로그인만 유지한다.

## 1. 결론

Apple 로그인은 iOS 전용으로 구현한다.

| 플랫폼 | 제공 로그인 |
|---|---|
| iOS | Google, 카카오, Apple 네이티브 로그인 |
| Android | Google, 카카오 로그인 |
| Web | 현재 지원 범위 유지, Apple 로그인 미제공 |

로그인 화면은 하나를 유지하고 Apple 버튼만 iOS 조건부로 렌더링한다. Android용 Apple 인증 코드, Services ID, 웹 callback은 만들지 않는다.

## 2. 목표 구조

```mermaid
flowchart TD
    UI[공통 로그인 화면] --> CHECK{iOS 여부}
    CHECK -->|iOS| BUTTON[Apple 공식 버튼 표시]
    CHECK -->|Android/Web| HIDE[Apple 버튼 미표시]
    BUTTON --> IOS[Apple 네이티브 인증]
    IOS -->|identityToken, authorizationCode, rawNonce| API[Apple Login API]

    API --> VERIFY[Apple 서명·issuer·audience·nonce 검증]
    VERIFY --> ACCOUNT[provider=APPLE, socialId=sub 조회/생성]
    ACCOUNT --> TOKEN[게하르방 access token 발급]
    TOKEN --> SESSION[공통 로그인 완료 처리]
```

## 3. Apple Developer 사전 설정

### Apple Developer 설정

- Apple Developer Program 계정과 Team ID 준비
- App Identifier `com.econovation.geharbang`에 Sign in with Apple capability 활성화
- Sign in with Apple 전용 Key 생성
- Key ID와 `.p8` 개인키를 비밀 저장소에 보관
- 운영 담당자가 키 만료·폐기·교체 책임자를 지정

- App ID의 primary identifier는 현재 Bundle ID를 사용
- `app.config.ts`에 `ios.usesAppleSignIn: true` 설정
- `expo-apple-authentication` config plugin 추가
- capability 변경 후 EAS iOS 바이너리 재빌드

## 4. 프론트엔드 설계

### 4.1 모듈 분리

예상 구조:

```text
src/services/login/apple/
├── appleLogin.ts             # iOS 네이티브 인증과 백엔드 요청
└── completeLogin.ts          # 토큰 저장과 화면 이동 공통 처리
```

Apple 로그인 인터페이스는 iOS에서만 호출한다.

```ts
type AppLoginResult = {
  accessToken: string;
  user: { id: string };
};

loginWithApple(): Promise<AppLoginResult>;
```

기존 `OauthLoginType`에 무조건 `apple`을 추가해 `apiMap` 하나로 처리하지 않는다. 현재 `oauthAuth.ts`는 브라우저 로그인만 가정하므로 다음처럼 역할을 분리한다.

- `useBrowserOauthLogin("kakao" | "google")`
- `useAppleLogin()`
- `completeLogin(result)`

### 4.2 iOS 네이티브 흐름

1. `AppleAuthentication.isAvailableAsync()`로 지원 여부 확인
2. 매 로그인마다 암호학적으로 안전한 raw nonce 생성
3. SHA-256 nonce와 `FULL_NAME`, `EMAIL` scope로 `signInAsync()` 호출
4. `identityToken`, `authorizationCode`를 raw nonce와 함께 백엔드에 POST
5. 백엔드 응답의 게하르방 access token과 user ID 저장
6. 사용자가 취소한 경우 오류 경고를 띄우지 않고 로그인 화면 유지

Apple은 이름을 최초 승인 시에만 제공할 수 있다. 이름이 null인 재로그인은 정상 흐름이며 로그인 실패로 처리하지 않는다.

### 4.3 로그인 버튼

- iOS에서는 Apple 공식 `AppleAuthenticationButton` 사용
- iOS에서는 Apple 버튼을 Google/Kakao와 동등한 가시성으로 배치
- `Platform.OS === "ios"`이고 Apple 인증을 사용할 수 있을 때만 버튼 표시
- Android와 Web에서는 Apple 버튼을 렌더링하지 않음

## 5. 백엔드 설계

### 5.1 API 계약

#### iOS 네이티브 로그인

```http
POST /api/v1/oauth/apple/login
Content-Type: application/json

{
  "identityToken": "...",
  "authorizationCode": "...",
  "rawNonce": "...",
  "givenName": "길동",
  "familyName": "홍"
}
```

응답은 기존 로그인 완료 처리와 같은 형태로 유지한다.

```json
{
  "accessToken": "...",
  "user": { "id": "123" }
}
```

### 5.2 검증 규칙

백엔드는 Apple ID token의 payload를 단순 디코딩하지 않고 다음을 모두 검증한다.

- Apple JWKS 공개키와 `kid`, `alg=RS256` 서명
- `iss=https://appleid.apple.com`
- `aud=com.econovation.geharbang`
- `exp`, `iat`
- iOS 요청의 nonce hash
- authorization code 교환 결과와 ID token의 `sub`

JWKS는 TTL을 두고 캐시하되 모르는 `kid`가 오면 한 번 강제 갱신한다.

### 5.3 client secret

Apple token API용 client secret은 고정 문자열이 아니라 `.p8` 키로 서명한 ES256 JWT다.

- header: `alg=ES256`, `kid=APPLE_KEY_ID`
- issuer: `APPLE_TEAM_ID`
- subject: `com.econovation.geharbang`
- audience: `https://appleid.apple.com`
- 짧은 만료 시간으로 생성 후 메모리 캐시

필요 환경변수:

```text
APPLE_TEAM_ID
APPLE_KEY_ID
APPLE_CLIENT_ID=com.econovation.geharbang
APPLE_PRIVATE_KEY
```

개인키와 Apple token은 로그에 출력하지 않는다.

### 5.4 계정 저장

- `Provider.APPLE` 추가
- 검증된 Apple `sub`를 `Oauth2Account.socialId`로 사용
- 이메일을 계정 식별자로 사용하지 않음
- `(provider, social_id)` 유니크 인덱스 추가
- Google/Kakao/Apple 계정은 자동 병합하지 않음

### 5.5 refresh token과 회원 탈퇴

authorization code 교환으로 받은 Apple refresh token은 암호화하여 저장한다. 회원 탈퇴 시:

1. Apple refresh token을 `/auth/revoke`로 철회
2. Apple credential 저장 데이터 삭제
3. 게하르방 사용자 데이터 삭제 또는 정책에 따른 익명화
4. 기기 SecureStore 토큰 삭제

회원 탈퇴 기능이 없는 현재 상태에서는 Apple 로그인 출시 조건이 충족되지 않으므로 별도 필수 작업으로 잡는다.

## 6. 보안 선행 작업

- Apple nonce 검증
- OAuth endpoint rate limit
- `(provider, socialId)` DB 유니크 제약
- 민감 토큰 로그 마스킹
- Apple HTTP 호출 timeout과 오류 코드 구분
- 현재 Google ID token의 서명·issuer·audience 검증 추가
- 현재 Google/Kakao의 access token query 전달 방식은 별도 보안 개선 작업으로 관리

## 7. 테스트 계획

### 백엔드

- iOS 정상 audience 검증
- 잘못된 서명, issuer, audience, nonce, 만료 토큰 거부
- JWKS 캐시와 key rotation
- authorization code 재사용 거부
- 신규·기존 사용자 로그인
- 동시 최초 로그인 중복 방지
- refresh token 암호화 저장과 탈퇴 시 revoke
- Apple 장애·timeout 처리

### 앱

- 실제 iPhone에서 최초 로그인과 재로그인
- 최초 로그인 이후 이름이 null인 경우
- 나의 이메일 가리기
- 사용자 취소
- SecureStore 저장과 앱 재시작
- Android에서 Apple 버튼이 표시되지 않는지 확인
- Web에서 Apple 버튼이 표시되지 않는지 확인
- Apple ID 설정에서 앱 권한 해제 후 재로그인

## 8. 구현 순서

1. [완료] Apple Developer App ID와 Key 설정
2. [완료] 백엔드 Apple client secret과 token/JWKS 검증 구현
3. [완료] `Provider.APPLE`과 DB 유니크 제약 SQL 추가
4. [완료] Apple login API와 기본 단위 테스트
5. [완료] iOS Expo capability, native login service, 공식 버튼 구현
6. [완료] 기존 SecureStore/Zustand 로그인 완료 처리 연결
7. [대기] 운영 환경변수 등록과 DB SQL 적용
8. [대기] refresh token 암호화 저장, 회원 탈퇴와 Apple revoke 구현
9. [대기] 실제 iPhone과 TestFlight에서 검증 후 출시

## 9. 완료 기준

- iOS 네이티브 Apple 로그인이 성공한다.
- Android와 Web에는 Apple 버튼이 표시되지 않는다.
- 위변조 token과 nonce 불일치를 서버가 거부한다.
- 최초 1회만 제공되는 이름이 유실되지 않으며 이후 null 응답도 정상 처리한다.
- 회원 탈퇴 시 Apple token 철회와 로컬 토큰 삭제가 완료된다.
- access token이 URL, 앱 로그, 서버 로그에 노출되지 않는다.

## 10. 공식 참고 문서

- [Expo AppleAuthentication](https://docs.expo.dev/versions/v54.0.0/sdk/apple-authentication/)
- [Apple token revocation](https://developer.apple.com/documentation/signinwithapplerestapi/revoke-tokens)
- [Apple 계정 삭제와 token 처리](https://developer.apple.com/documentation/technotes/tn3194-handling-account-deletions-and-revoking-tokens-for-sign-in-with-apple)
- [App Review Guidelines 4.8](https://developer.apple.com/app-store/review/guidelines/)
