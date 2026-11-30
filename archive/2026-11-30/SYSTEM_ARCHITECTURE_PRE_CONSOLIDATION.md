# 게하르방 시스템 기술 스택 및 아키텍처

> 과거 시스템 문서 원문이다. 현재 구조는 docs/SYSTEM_OVERVIEW.md·루트 ARCHITECTURE.md를 따른다. 버전·미구현·운영 절차와 상대 링크는 당시 작업 폴더 기준이다.

> 기준일: 2026-09-16
> 범위: `Geharbang-FE`, `Geharbang-BE` 및 저장소에서 확인 가능한 운영 배포 구성
> 목적: 신규 개발자 온보딩, 기능 변경 영향 분석, 배포 및 장애 대응을 위한 전체 시스템 안내서

## 1. 시스템 요약

게하르방은 제주 게스트하우스 탐색과 스텝 구인·구직을 중심으로 다음 기능을 제공하는 모바일 플랫폼이다.

- 게스트하우스 목록, 추천, 지도, 상세, 찜, 리뷰
- 스텝 구인 공고 목록, 추천, 상세, 지원 및 지원자 관리
- 카카오·구글 소셜 로그인과 사장님 인증
- 1:1 채팅, 인앱 알림, Expo 푸시 알림
- 네이버 지도 기반 주소 검색·지오코딩
- AI 챗봇과 게스트하우스 리뷰 분석

전체 구조는 **Expo/React Native 모바일 앱 + Spring Boot 모듈형 모놀리스 API + MySQL**이다. 실시간 채팅은 REST와 WebSocket을 함께 사용하고, AI 기능은 Spring Boot가 별도 AI 서버 앞의 게이트웨이 역할을 한다. 업로드 파일은 서버 로컬 볼륨에 저장하고 nginx가 직접 제공한다.

```mermaid
flowchart LR
    U[사용자] --> APP[Expo React Native 앱]

    APP -->|HTTPS REST /api/v1| NGINX[nginx]
    APP <-->|WSS /ws/chats| NGINX
    APP -->|OAuth 브라우저 세션| SOCIAL[카카오 / 구글]
    APP -->|네이티브 지도 렌더링| NAVERMAP[네이버 지도 SDK]
    APP <-->|OS 푸시| EXPO[Expo Push Service]

    NGINX -->|API reverse proxy| API[Spring Boot API]
    NGINX -->|/images, /files| FILES[(공유 파일 볼륨)]
    API --> MYSQL[(MySQL)]
    API --> FILES
    API --> SOCIAL
    API --> NAVERAPI[네이버 Local / Geocoding API]
    API --> EXPO
    API --> CHAT_AI[게하르방 AI / RAG 서버]
    API --> REVIEW_AI[리뷰 분석 AI 서버]

    APP -. 오류 이벤트 .-> SENTRY[Sentry]
    API -. 빌드 소스맵·소스 컨텍스트 .-> SENTRY
```

## 2. 저장소 구성

현재 프론트엔드와 백엔드는 각각 독립된 Git 저장소다.

```text
Geharbang/
├── Geharbang-FE/             # Expo 기반 모바일 앱
│   ├── app/                  # Expo Router 화면과 레이아웃
│   ├── src/                  # hooks, services, stores, types, 공통 UI
│   ├── public/               # 폰트, 이미지, SVG
│   ├── android/              # Expo prebuild로 생성된 Android 네이티브 프로젝트
│   ├── app.config.ts         # 앱 식별자, 버전, 네이티브 플러그인
│   ├── eas.json              # EAS 빌드 프로필
│   └── package.json
│
├── Geharbang-BE/             # Spring Boot API 서버
│   ├── src/main/java/guesthouse/
│   ├── src/main/resources/   # profile 설정과 수동 DB 변경 SQL
│   ├── src/test/             # 단위·통합 테스트
│   ├── .github/workflows/    # 백엔드 CI/CD
│   └── build.gradle
│
└── SYSTEM_ARCHITECTURE.md    # 이 문서
```

세부 구현 설명은 각 저장소의 `ARCHITECTURE.md`를 참고한다. 이 문서는 두 저장소와 운영 구성을 한 흐름으로 설명하는 상위 문서다.

### 계획 중인 Apple 로그인

Apple 로그인은 아직 구현되지 않았다. iOS에서만 Apple 네이티브 인증을 추가하고 Android/Web은 기존 Google·카카오 로그인을 유지한다. 검증된 Apple `sub` 기반 계정 조회와 게하르방 JWT 발급은 백엔드가 처리한다. 상세 API 계약, 보안 규칙, 회원 탈퇴와 토큰 철회 계획은 [`APPLE_LOGIN_IMPLEMENTATION_PLAN.md`](./APPLE_LOGIN_IMPLEMENTATION_PLAN.md)를 참고한다.

## 3. 기술 스택

### 3.1 프론트엔드

| 구분 | 기술 | 현재 버전/설정 | 역할 |
|---|---|---:|---|
| 언어 | TypeScript | `~5.9.2` | 앱 코드와 API 타입 정의 |
| UI 런타임 | React | `19.1.0` | 컴포넌트 구성 |
| 모바일 | React Native | `0.81.5` | Android/iOS UI 및 네이티브 연동 |
| 앱 플랫폼 | Expo | `~54.0.36` | 개발·네이티브 구성·빌드 |
| 라우팅 | Expo Router | `~6.0.23` | 파일 기반 화면 라우팅과 딥링크 |
| 서버 상태 | TanStack React Query | `^5.90.5` | API 조회 캐시, mutation, 무효화 |
| 클라이언트 상태 | Zustand | `^5.0.8` | 인증 상태와 다단계 입력 폼 |
| HTTP | Axios | `^1.13.1` | 공개·선택 인증·필수 인증 API 호출 |
| 영속 저장 | AsyncStorage | `2.2.0` | 작성 중인 게스트하우스·공고 폼 |
| 보안 저장 | Expo SecureStore | `~15.0.8` | access token과 user ID |
| 스타일 | NativeWind + Tailwind CSS | `4.2.1` / `3.4.18` | RN 유틸리티 스타일 |
| 지도 | `@mj-studio/react-native-naver-map` | `^2.8.0` | 네이버 지도와 마커 렌더링 |
| 푸시 | Expo Notifications | `~0.32.17` | 권한, Expo push token, 알림 클릭 처리 |
| 오류 추적 | Sentry React Native | `~7.2.0` | 앱 런타임 오류 수집 |
| 빌드·배포 | EAS Build | production=AAB | 개발 APK와 스토어용 Android App Bundle 생성 |

앱 설정의 현재 배포 버전은 `app.config.ts` 기준 `1.2.5`, Android `versionCode: 15`, iOS `buildNumber: 12`다. `package.json`의 npm 패키지 버전 `1.2.3`과는 별도 값이므로 스토어 버전은 `app.config.ts`를 기준으로 판단한다.

### 3.2 백엔드

| 구분 | 기술 | 현재 버전/설정 | 역할 |
|---|---|---:|---|
| 언어 | Java | 21 | 서버 애플리케이션 |
| 프레임워크 | Spring Boot | `3.5.6` | REST API와 애플리케이션 구성 |
| 웹 | Spring MVC | Boot managed | 동기 HTTP API |
| 외부 HTTP | WebClient / RestClient | Spring WebFlux 포함 | OAuth, 지도, Expo Push, AI 서버 호출 |
| 실시간 통신 | Spring WebSocket | Boot managed | 채팅 메시지 서버 푸시 |
| 데이터 접근 | Spring Data JPA | Boot managed | 엔티티 영속화와 트랜잭션 |
| ORM | Hibernate ORM/Spatial | `6.5.2.Final` | MySQL 매핑과 `POINT SRID 4326` 좌표 |
| 동적 조회 | QueryDSL | `5.0.0 jakarta` | 목록 필터·정렬 쿼리 |
| 인증 토큰 | JJWT | `0.12.5` | HS256 JWT 발급·검증 |
| 입력 검증 | Bean Validation | Boot managed | 요청 DTO 유효성 검사 |
| API 문서 | springdoc OpenAPI | `2.8.8` | Swagger UI와 OpenAPI 문서 |
| 상태 확인 | Spring Actuator | Boot managed | `/actuator/health` |
| 테스트 | JUnit 5 + Spring Boot Test | Boot managed | H2 기반 테스트 |
| 빌드 | Gradle Wrapper | Java toolchain 21 | `dev.jar` 생성 |
| 오류 관측 | Sentry Gradle Plugin | `6.2.0` | 서버 빌드의 소스 컨텍스트 업로드 |

### 3.3 데이터·인프라·외부 서비스

| 영역 | 구성 | 역할 |
|---|---|---|
| 운영 DB | MySQL 8 계열 | 서비스 영속 데이터와 공간 좌표 저장 |
| 테스트 DB | H2 in-memory | 백엔드 자동 테스트 |
| 진입점 | nginx | HTTPS 종료, API reverse proxy, 정적 파일 제공 |
| 앱 서버 | Docker의 `server-dev` | Spring Boot `dev.jar` 실행 |
| DB 서버 | Docker의 `server-mysql` | MySQL 실행 |
| 파일 서버 | nginx + 공유 Docker 볼륨 | 이미지·인증서 제공 |
| 서버 호스트 | Mac mini self-hosted runner | 백엔드 운영 컨테이너와 배포 실행 |
| CI/CD | GitHub Actions | Gradle 빌드, artifact 전달, Docker 재배포, Discord 알림 |
| 모바일 배포 | EAS Build + 앱 스토어 | Android AAB 및 개발/미리보기 APK |
| OAuth | Kakao, Google | 사용자 소셜 로그인 |
| 지도 | Naver Map SDK 및 Local/Geocoding API | 지도 표시, 장소 검색, 주소↔좌표 변환 |
| 알림 | Expo Push API | Android/iOS OS 푸시 발송 |
| AI 챗봇 | 별도 게하르방 AI/RAG 서버 | 질문 분류, 서비스·관광·숙소·공고 답변 |
| 리뷰 AI | 별도 리뷰 분석 서버 | 리뷰 카테고리, 키워드, 운영자 리포트 |
| 관측 | Sentry | 모바일 오류와 서버 빌드 소스 컨텍스트 |

## 4. 프론트엔드 아키텍처

### 4.1 계층 구조

프론트엔드는 화면, 훅, API 서비스, HTTP 클라이언트, 타입·상태 계층으로 나뉜다.

```mermaid
flowchart TD
    SCREEN[app 화면 / 컴포넌트] --> HOOK[src/hooks 기능 훅]
    HOOK --> QUERY[TanStack Query]
    HOOK --> STORE[Zustand Store]
    QUERY --> SERVICE[src/services API 함수]
    SERVICE --> AXIOS[Axios 인스턴스]
    AXIOS --> API[Spring Boot API]
    STORE --> ASYNC[AsyncStorage]
    STORE --> SECURE[SecureStore]
    TYPES[src/types] -. 계약 타입 .-> SCREEN
    TYPES -. 계약 타입 .-> SERVICE
```

| 계층 | 위치 | 책임 |
|---|---|---|
| 화면·라우트 | `Geharbang-FE/app` | 렌더링, 라우팅, 사용자 이벤트 |
| 공통 UI | `Geharbang-FE/src/components` | 버튼, 폼, 모달, 지도 카드, 리뷰 UI |
| 기능 훅 | `Geharbang-FE/src/hooks` | query/mutation 조합과 화면용 상태 변환 |
| API 서비스 | `Geharbang-FE/src/services` | endpoint, 요청 DTO, 응답 추출 |
| 전역 상태 | `Geharbang-FE/src/stores` | 인증, 다단계 폼, 홈 새로고침, 활성 채팅방 |
| 타입 | `Geharbang-FE/src/types` | API·화면·도메인 모델 타입 |
| 유틸리티 | `Geharbang-FE/src/utils` | 토큰, 상수, 변환, 네비게이션 보조 |
| 공통 설정 | `Geharbang-FE/src/config` | API와 asset base URL |

화면이 Axios를 직접 호출하지 않고 보통 `화면 → 훅 → 서비스 → Axios` 순서로 요청한다. 서버 응답은 React Query가 소유하고, 사용자가 작성 중인 폼처럼 서버와 무관한 상태는 Zustand가 소유한다.

### 4.2 라우팅과 주요 화면

Expo Router에서 `app` 아래의 파일 경로가 화면 경로가 된다. `[id]`는 동적 ID이고 `(tabs)`는 URL에 노출되지 않는 라우트 그룹이다.

하단 탭은 다음 다섯 개다.

| 탭 | 파일 | 주요 기능 |
|---|---|---|
| 홈 | `app/(tabs)/index.tsx` | 주간 PICK, 지역별 숙소·공고 추천 |
| 지도 | `app/(tabs)/map.tsx` | 숙소·공고 마커, 필터, 상세 이동 |
| AI | `app/(tabs)/ai.tsx` | 텍스트·이미지 AI 채팅, 로그인 대화 기록 |
| 채팅 | `app/(tabs)/chats.tsx` | 채팅방 목록과 읽지 않은 수 |
| 내정보 | `app/(tabs)/profile.tsx` | 프로필, 지원서, 운영자·사장님 기능 |

주요 상세·작성 경로:

- `/guestHouse`, `/guestHouse/guestHouseDetail/[id]`, `/guestHouse/enroll/*`
- `/step`, `/step/stepDetail/[id]`, `/step/recruitment/*`
- `/application/create/*`, `/my/application/*`
- `/chats/[roomId]`, `/notifications`
- `/operator/verify`, `/operator/management`, `/operator/detail/[id]`

### 4.3 상태 소유권

| 데이터 종류 | 소유 도구 | 예시 |
|---|---|---|
| API 서버 데이터 | React Query | 목록, 상세, 추천, 리뷰, 알림, 채팅방 |
| 로그인 메모리 상태 | Zustand | `accessToken`, `isAuthReady` |
| 민감 인증 데이터 | SecureStore | access token, user ID |
| 작성 중 폼 | Zustand + AsyncStorage persist | 게스트하우스 등록, 공고 등록 |
| 단순 화면 상태 | React state | 필터, 선택 탭, 모달, 입력값 |
| 실시간 채팅 반영 | WebSocket + React Query cache | 새 메시지와 채팅방 캐시 갱신 |

루트 레이아웃은 폰트와 SecureStore의 인증 데이터를 모두 불러온 뒤 splash를 닫는다. 같은 위치에서 QueryClient, 푸시 알림 전역 effect, 전역 채팅 WebSocket을 초기화한다.

### 4.4 API 클라이언트

`src/services/api/customAxios.ts`에는 목적이 다른 세 인스턴스가 있다.

| 인스턴스 | 토큰 | 용도 |
|---|---|---|
| `axiosPublic` | 미첨부 | 완전 공개 API |
| `axiosOptionalAuth` | 있으면 첨부 | 비로그인도 가능하지만 로그인 시 찜·내 리뷰 정보를 함께 받는 API |
| `axiosPrivate` | 있으면 첨부, 서버에서 필수 검증 | 로그인 전용 API |

`axiosOptionalAuth`는 저장된 토큰이 서버에서 `401 INVALID_TOKEN`으로 거부되면 토큰을 삭제한 뒤 한 번 비로그인 요청으로 재시도한다. 현재 refresh token 재발급 흐름은 없다.

API URL 우선순위는 다음과 같다.

```text
EXPO_PUBLIC_API_URL
  → EXPO_PUBLIC_BASE_URL
  → https://geharbang.org
```

asset URL은 `EXPO_PUBLIC_ASSET_URL`을 가장 먼저 사용하며, 상대 경로는 `buildAssetUrl()`로 절대 URL로 변환한다.

### 4.5 네이티브 구성

`app.config.ts`가 앱 식별자, 딥링크, 네이버 지도, 알림, 이미지 선택, SecureStore, Sentry 플러그인을 구성한다.

- 앱 scheme: `geharbang`
- Android package / iOS bundle ID: `com.econovation.geharbang`
- OAuth callback: `geharbang://oauth-callback`
- Expo New Architecture: 활성화
- Android production 산출물: AAB

네이버 지도 client ID처럼 네이티브 manifest에 들어가는 설정을 바꾸면 Metro 재시작만으로 반영되지 않는다. development build 또는 production AAB를 다시 생성해야 한다.

### 4.6 홈 데이터의 출처

홈의 데이터 소유 위치가 둘로 나뉘어 있어 운영 시 특히 주의해야 한다.

| 영역 | 출처 | 변경 반영 방법 |
|---|---|---|
| 상단 주간 PICK 슬라이드 | `WeeklyPickSlideshow.tsx`의 로컬 배열·이미지·숙소 ID | 프론트 수정 후 앱 재빌드·업데이트 |
| 지역별 숙소 추천 | `/api/v1/guest-houses/recommendation` | 백엔드 데이터·로직 변경 |
| 지역별 스텝 추천 | `/api/v1/staff-recruitment/recommendation` | 백엔드 데이터·로직 변경 |

현재 주간 PICK은 CMS/API가 아니므로 백엔드만으로 카드명·이미지·목적지 ID를 안전하게 변경할 수 없다.

## 5. 백엔드 아키텍처

### 5.1 아키텍처 스타일

백엔드는 하나의 Spring Boot 프로세스 안에서 업무 도메인별 패키지를 분리한 **모듈형 모놀리스**다. 별도의 마이크로서비스로 분리되어 있지는 않다.

일반적인 요청 흐름:

```mermaid
flowchart LR
    HTTP[HTTP 요청] --> RESOLVER[UserIdResolver]
    RESOLVER --> CONTROLLER[Controller]
    CONTROLLER --> SERVICE[Service / Transaction]
    SERVICE --> REPO[JPA / QueryDSL Repository]
    REPO --> DB[(MySQL)]
    SERVICE --> MAPPER[Mapper / Response DTO]
    MAPPER --> CONTROLLER
    SERVICE -. 도메인 이벤트 .-> ASYNC[AFTER_COMMIT 비동기 Listener]
    ASYNC --> EXTERNAL[AI / Push 외부 서비스]
```

| 계층 | 책임 |
|---|---|
| Controller | HTTP 매핑, `@UserId` 수신, 요청 검증, 응답 상태 |
| Service | 권한, 업무 규칙, 트랜잭션, 도메인 간 조합 |
| Repository | JPA 기본 CRUD와 QueryDSL 동적 조회 |
| Entity/VO | DB 상태와 enum·값 객체 |
| DTO/Mapper | 외부 API 계약과 엔티티 변환 |
| Exception | 도메인 오류 코드와 공통 JSON 오류 응답 |
| Event Listener | 커밋 이후 리뷰 분석·AI 인덱스 동기화 |

### 5.2 도메인 모듈

| 패키지 | 역할 |
|---|---|
| `oauth2` | 카카오·구글 OAuth, 신규 사용자 생성, JWT 발급 |
| `user` | 프로필과 사용자 권한 정보 |
| `application` | 스텝 지원서 작성·조회와 프로필 이미지 |
| `application_record` | 공고 지원, 답변 snapshot, 합격 처리 |
| `certificate` | 사장님 증빙 제출과 운영자 승인·거절 |
| `guestHousePost` | 숙소, 객실, 파티, 편의시설, 이미지, 목록·상세·지도 |
| `staffrecruitment` | 구인 공고, 직무, 질문, 이미지, 목록·상세·지도 |
| `wish` | 숙소와 공고 찜 |
| `review` | 숙소·공고 리뷰, 이미지, 평점 요약 |
| `review.analysis` | 리뷰 인사이트 cache와 운영자 리포트 |
| `chat` | 채팅방, 메시지, REST 저장, WebSocket 전달 |
| `notification` | 인앱 알림, 설정, push token, Expo 푸시 |
| `map` | 네이버 장소 검색과 주소·좌표 변환 proxy |
| `ai` | AI 채팅 gateway, 대화 이력, RAG 인덱스 동기화 |
| `common` | 공통 설정, `@UserId`, 예외, 감사 시간 |

### 5.3 API 그룹

모든 공개 업무 API는 기본적으로 `/api/v1` 아래에 있다.

| API prefix | 주요 기능 |
|---|---|
| `/api/v1/oauth` | 소셜 로그인 URL과 callback |
| `/api/v1/user` | 사용자 프로필 |
| `/api/v1/application` | 지원서, 공고 지원, 이미지 업로드 |
| `/api/v1/application-records` | 지원자 목록·상세·합격, 내 지원 내역 |
| `/api/v1/certificate` | 사장님 인증과 운영자 심사 |
| `/api/v1/guest-houses` | 숙소 CRUD, 필터, 추천, 지도, 상세 |
| `/api/v1/staff-recruitment` | 공고 CRUD, 필터, 추천, 지도, 상세 |
| `/api/v1/wish` | 숙소·공고 찜 |
| `/api/v1/reviews` 및 리소스 하위 `/reviews` | 리뷰 CRUD와 요약 |
| `/api/v1/notifications` | 인앱 알림 |
| `/api/v1/notification-settings` | 푸시 설정 |
| `/api/v1/push-tokens` | 기기 push token 등록·해제 |
| `/api/v1/chats` | 채팅방과 메시지 REST API |
| `/api/v1/maps` | 네이버 검색·geocode proxy |
| `/api/v1/ai` | AI 채팅, 이미지 질문, 로그인 대화 기록 |

Swagger UI는 운영 기준 `https://geharbang.org/swagger-ui/index.html`, OpenAPI JSON은 `/v3/api-docs`다.

### 5.4 인증과 권한

Spring Security filter chain 대신 커스텀 `HandlerMethodArgumentResolver`를 사용한다.

```text
Authorization: Bearer {accessToken}
  → @UserId가 붙은 Controller 파라미터
  → UserIdResolver
  → TokenProcessor.parseAccessToken()
  → JWT signature, subject=AT, 만료 검증
  → DB에 사용자가 존재하는지 검증
  → userId를 Controller에 주입
```

- JWT 알고리즘: HS256
- claim: `userId`
- subject: access token은 `AT`, refresh token은 `RT`
- `@UserId Long userId`: 로그인 필수
- `@UserId(required = false) Long userId`: 비로그인 허용
- 사장님·운영자 권한은 서비스 계층에서 사용자·인증서 상태를 확인

`TokenProcessor`에는 refresh token 생성·검증 코드가 있으나 현재 로그인 응답과 프론트에는 refresh token 저장·재발급 endpoint가 없다. 실제 세션은 access token 단독 방식이다.

### 5.5 데이터 접근과 트랜잭션

- 단순 CRUD: Spring Data JPA repository
- 복합 필터·정렬: QueryDSL `JPAQueryFactory`
- 좌표: Hibernate Spatial + MySQL `POINT SRID 4326`
- 생성 ID: 대부분 MySQL `IDENTITY` 자동 증가
- 생성·수정 시각: `TimeEntity` + JPA Auditing
- 리뷰 변경 후 분석과 숙소·공고 변경 후 AI 인덱스 동기화: `AFTER_COMMIT` + `@Async`

비동기 후처리는 원래 DB 트랜잭션을 롤백시키지 않는다. AI 서버 호출 실패는 로그에 남고 핵심 CRUD는 성공 상태를 유지한다. 따라서 외부 AI 인덱스는 일시적으로 운영 DB와 불일치할 수 있으며 재동기화 수단이 필요하다.

### 5.6 예외 처리

도메인 서비스는 공통 `GuestHouseException` 계열과 각 도메인의 `ErrorCode`를 사용한다. `GlobalExceptionHandler`가 HTTP 상태, 오류 코드, 메시지를 공통 응답으로 변환한다. 입력 DTO의 Bean Validation 오류도 공통 처리 대상이다.

## 6. 핵심 데이터 모델

다음은 물리 테이블의 모든 컬럼이 아니라 업무 관계 중심의 모델이다.

```mermaid
erDiagram
    USER ||--o| OAUTH_ACCOUNT : login
    USER ||--o| APPLICATION : writes
    USER ||--o{ CERTIFICATE : submits
    USER ||--o{ GUEST_HOUSE_POST : owns
    USER ||--o{ STAFF_RECRUITMENT : owns
    USER ||--o{ APPLICATION_RECORD : applies
    USER ||--o{ WISH : creates
    USER ||--o{ REVIEW : writes
    USER ||--o{ NOTIFICATION : receives
    USER ||--o{ PUSH_TOKEN : registers

    GUEST_HOUSE_POST ||--o{ ROOM : contains
    GUEST_HOUSE_POST ||--o{ PARTY : contains
    GUEST_HOUSE_POST ||--o{ AMENITY : contains
    GUEST_HOUSE_POST ||--o{ GUEST_HOUSE_IMAGE : has
    GUEST_HOUSE_POST ||--o{ STAFF_RECRUITMENT : contextual
    GUEST_HOUSE_POST ||--o{ REVIEW : receives
    GUEST_HOUSE_POST ||--o{ WISH : receives

    STAFF_RECRUITMENT ||--o{ RECRUITMENT_JOB : contains
    STAFF_RECRUITMENT ||--o{ RECRUITMENT_QUESTION : asks
    STAFF_RECRUITMENT ||--o{ APPLICATION_RECORD : receives
    STAFF_RECRUITMENT ||--o{ REVIEW : receives
    STAFF_RECRUITMENT ||--o{ WISH : receives

    APPLICATION_RECORD ||--o{ QUESTION_ANSWER : contains
    APPLICATION_RECORD ||--o| CHAT_ROOM : opens
    CHAT_ROOM ||--o{ CHAT_MESSAGE : contains

    REVIEW ||--o{ REVIEW_IMAGE : has
    GUEST_HOUSE_POST ||--o| REVIEW_ANALYSIS_CACHE : summarized
    AI_CONVERSATION ||--o{ AI_MESSAGE : contains
    USER ||--o{ AI_CONVERSATION : owns
```

중요한 구현 특성:

- `Application → User`는 JPA `@OneToOne` 관계다.
- 그 외 다수 관계는 JPA 연관 객체가 아니라 `ownerId`, `guestHousePostId`, `userId` 같은 `Long` 값으로 연결한다.
- 이 방식은 도메인 간 결합을 줄이지만, 모든 관계에 DB foreign key가 자동으로 생긴다고 가정하면 안 된다.
- 리뷰는 `targetType`과 숙소 또는 공고 ID를 사용해 두 리소스를 하나의 도메인에서 처리한다.
- `ApplicationRecord`는 지원 당시 지원서 내용을 snapshot 문자열로 보존한다.
- 리뷰 분석 결과와 AI 대화 context는 JSON 문자열/LONGTEXT로 저장한다.

## 7. 주요 실행 흐름

### 7.1 소셜 로그인

```mermaid
sequenceDiagram
    participant App as 모바일 앱
    participant API as Spring Boot
    participant OAuth as Kakao/Google
    participant DB as MySQL

    App->>API: GET /api/v1/oauth/{provider}/login
    API-->>App: provider loginUri
    App->>OAuth: WebBrowser auth session
    OAuth->>API: callback?code=...
    API->>OAuth: code를 token/user info로 교환
    API->>DB: OAuth 계정 조회, 신규면 User와 계정 생성
    API->>API: HS256 access token 생성
    API-->>App: geharbang://oauth-callback?accessToken=...&userId=...
    App->>App: SecureStore 저장, Zustand 갱신
```

### 7.2 게스트하우스·공고 조회

1. 화면이 filter state를 구성한다.
2. React Query 훅이 서비스 함수를 호출한다.
3. 선택 인증 Axios가 access token을 가능하면 첨부한다.
4. Controller가 filter DTO/VO와 선택적 user ID를 Service로 넘긴다.
5. QueryDSL이 필터·정렬·페이지 쿼리를 실행한다.
6. 로그인 사용자라면 `isWished`, 내 리뷰 가능 상태 같은 사용자별 필드를 조합한다.
7. React Query가 응답을 cache하고 화면을 다시 렌더링한다.

### 7.3 채팅

채팅은 **REST가 저장과 권한 검증의 기준**, **WebSocket은 서버에서 클라이언트로 실시간 전달하는 통로**다.

```text
앱 POST /api/v1/chats/rooms/{roomId}/messages
  → 서버가 참여자 권한 검증
  → chat_message DB 저장
  → 채팅방 lastMessage 갱신
  → 상대가 해당 방에 없으면 인앱/푸시 알림 생성
  → 연결된 사용자 WebSocket 세션으로 저장된 메시지 broadcast
  → 앱이 React Query 채팅 cache 갱신
```

WebSocket endpoint는 `/ws/chats?token={accessToken}&roomId={roomId}`다. 클라이언트가 WebSocket으로 메시지를 저장하지 않으므로 연결 유실 시 REST 재조회로 복구할 수 있다.

### 7.4 알림

1. 인증 승인·거절, 공고 지원, 합격, 채팅 메시지 같은 업무 이벤트가 발생한다.
2. 서버가 `notification` 테이블에 인앱 알림을 먼저 저장한다.
3. transaction commit 후 push 설정과 활성 token을 확인한다.
4. Expo Push API로 OS 알림을 전송한다.
5. 앱은 알림 클릭의 target type과 target ID를 화면 경로로 변환한다.

Expo 전송 실패가 핵심 업무 트랜잭션을 롤백하지 않도록 분리되어 있다. Expo가 invalid token으로 판정한 token은 비활성화한다.

### 7.5 AI 채팅

```text
앱 /api/v1/ai/chat 또는 /chat/image
  → Spring이 입력·이미지 크기·실제 파일 signature 검증
  → 별도 게하르방 AI/RAG 서버 호출
  → 비로그인: DB에 대화 미저장
  → 로그인: ai_conversation + ai_conversation_message 저장
  → 공개 응답 DTO로 앱에 반환
```

- 이미지 질문 제한: 5MB, JPEG/PNG/WebP/HEIC/HEIF
- 로그인 대화: 목록, 상세 복원, 삭제 지원
- 숙소·공고 변경: transaction commit 뒤 AI 인덱스 endpoint에 비동기 UPSERT/DELETE
- 내부 인덱싱 데이터 API: `X-AI-Data-Key`로 보호

### 7.6 리뷰 분석

리뷰가 변경되면 commit 이후 비동기로 리뷰 AI 서버를 호출한다. 카테고리, 키워드, 운영자용 보고서를 `review_analysis_cache`에 저장한다. AI 분석 서버가 실패하면 빈 결과 또는 이전 cache를 활용할 수 있도록 핵심 리뷰 CRUD와 분리되어 있다.

### 7.7 파일 업로드와 제공

```text
앱 multipart upload
  → Spring Boot가 파일 검증·이름 생성
  → IMAGE_DIRECTORY_PATH 또는 CERTIFICATE_DIRECTORY_PATH에 저장
  → DB에는 URL 경로 저장
  → nginx가 공유 볼륨에서 /images/* 또는 /files/certifications/* 직접 제공
```

Spring Boot가 파일 다운로드 byte stream을 제공하지 않으므로 API 서버 부하를 줄일 수 있다. 반면 단일 호스트의 로컬 볼륨에 의존하므로 서버 이전·다중 인스턴스화 시 object storage로의 이전이 필요하다.

## 8. 운영 및 배포 아키텍처

### 8.1 백엔드 운영 구성

저장소의 GitHub Actions와 기존 운영 문서 기준 구성이다. Docker compose, Dockerfile, nginx 설정, `deploy.sh` 자체는 배포 호스트의 `/Users/brains/guesthouse/jeju`에서 관리되며 이 저장소에는 없다.

```mermaid
flowchart TD
    PUSH[dev 또는 dev-test push] --> UBUNTU[GitHub-hosted Ubuntu runner]
    UBUNTU --> BUILD[Java 21 / ./gradlew build]
    BUILD --> ARTIFACT[dev.jar artifact]
    ARTIFACT --> MAC[Mac mini self-hosted runner]
    MAC --> COPY[/Users/brains/guesthouse/jeju/archive]
    COPY --> DEPLOY[deploy.sh]
    DEPLOY --> IMAGE[server:geharbang image 재빌드]
    IMAGE --> APP[server-dev 재생성]
    APP --> HEALTH[상태·API 확인]
    DEPLOY --> DISCORD[성공/실패 Discord 알림]
```

운영 컨테이너:

| 컨테이너 | 역할 | 네트워크 |
|---|---|---|
| `server-nginx` | HTTPS, reverse proxy, 파일 제공 | `guesthouse` |
| `server-dev` | Spring Boot API | `guesthouse` |
| `server-mysql` | MySQL | `guesthouse` |

애플리케이션 코드 배포는 `server-dev`를 다시 만드는 흐름이며, 일반적으로 MySQL과 nginx는 재생성하지 않는다.

### 8.2 프론트엔드 빌드

`eas.json`의 프로필:

| profile | Android | 목적 |
|---|---|---|
| `development` | development client APK | 로컬 네이티브 기능 개발 |
| `preview` | 내부 배포 APK | 설치형 사전 검증 |
| `production` | AAB | Google Play 등록 |

현재 프론트 저장소에는 GitHub Actions workflow가 없다. 빌드와 스토어 제출은 EAS CLI를 수동 실행하는 방식이다.

```bash
cd Geharbang-FE
npm install
npx expo start
npx expo run:android
npx eas build -p android --profile production
```

## 9. 환경변수

실제 값은 문서나 Git에 넣지 않는다. 두 저장소 모두 `.env`를 사용하며 Git ignore 대상이다.

### 9.1 프론트엔드

| 변수 | 구분 | 용도 |
|---|---|---|
| `EXPO_PUBLIC_API_URL` | 앱 runtime 공개값 | API base URL |
| `EXPO_PUBLIC_BASE_URL` | 앱 runtime 공개값 | API/asset fallback URL |
| `EXPO_PUBLIC_ASSET_URL` | 앱 runtime 공개값 | 이미지·파일 base URL |
| `EXPO_PUBLIC_SENTRY_DSN` | 앱 runtime 공개값 | Sentry DSN |
| `NAVER_MAP_CLIENT_ID` | native build 설정 | 네이버 지도 SDK 인증 |
| `SENTRY_ORG` | build 설정 | Sentry 조직 |
| `SENTRY_PROJECT` | build 설정 | Sentry 프로젝트 |
| `SENTRY_AUTH_TOKEN` | build secret | Sentry artifact 업로드 |

`EXPO_PUBLIC_*` 값은 앱 bundle에서 확인 가능한 공개 설정이다. 비밀번호나 API secret을 넣으면 안 된다. 네이버 Local/Geocoding secret은 백엔드에만 둔다.

### 9.2 백엔드

| 변수 그룹 | 주요 변수 | 용도 |
|---|---|---|
| DB | `DB_URL`, `DB_USERNAME`, `DB_PASSWORD` | MySQL 연결 |
| OAuth | `KAKAO_CLIENT_ID`, `KAKAO_REDIRECT_URI`, `GOOGLE_CLIENT_ID`, `GOOGLE_REDIRECT_URI`, `GOOGLE_SECRET_KEY`, `BASE_REDIRECT_URI` | 소셜 로그인·앱 복귀 |
| JWT | `JWT_SECRET_KEY`, `JWT_ACCESS_EXPIRATION_TIME`, `JWT_REFRESH_EXPIRATION_TIME` | 토큰 서명·만료 |
| 파일 | `IMAGE_DIRECTORY_PATH`, `CERTIFICATE_DIRECTORY_PATH` | 업로드 저장 위치 |
| 네이버 | `NAVER_MAP_CLIENT_ID`, `NAVER_MAP_CLIENT_SECRET`, `NAVER_LOCAL_CLIENT_ID`, `NAVER_LOCAL_CLIENT_SECRET` | 서버측 지도·검색 API |
| AI | `GEHARBANG_AI_BASE_URL`, `REVIEW_AI_BASE_URL`, `AI_DATA_KEY` | AI 서버와 내부 인덱스 인증 |
| 관측 | `SENTRY_DSN`, CI의 `SENTRY_AUTH_TOKEN` | 오류 관측·소스 업로드 |

## 10. 개발·검증 명령어

### 10.1 프론트엔드

```bash
cd Geharbang-FE
npm install
npx tsc --noEmit
npx expo-doctor
npx expo export --platform android
```

네이티브 설정 검증이 필요하면:

```bash
npx expo prebuild --platform android --no-install
npx expo run:android
```

### 10.2 백엔드

```bash
cd Geharbang-BE
./gradlew test
./gradlew bootRun
./gradlew build
```

기본 Spring profile은 `local`, 서버 배포는 `dev`, 테스트는 H2 기반 `test`다.

## 11. 품질·보안·운영상 주의점

### 11.1 현재 잘 분리된 부분

- 서버 상태와 로컬 폼 상태를 React Query와 Zustand로 분리했다.
- 공개·선택 인증·필수 인증 HTTP client를 구분했다.
- 채팅 저장을 REST에 두어 WebSocket 유실을 복구할 수 있다.
- 네이버 API secret을 앱에 넣지 않고 백엔드 proxy로 보호한다.
- 알림·리뷰 분석·AI 인덱스를 commit 이후 처리해 핵심 트랜잭션과 분리한다.
- 외부에 반환하는 DTO와 JPA 엔티티를 분리한다.
- AI 이미지의 MIME 문자열뿐 아니라 파일 signature도 검사한다.

### 11.2 기술 부채와 위험

아래 항목은 현재 코드에서 확인되는 운영상 우선 점검 대상이다.

| 우선순위 | 항목 | 현재 영향 | 권장 방향 |
|---:|---|---|---|
| 높음 | DB schema가 `ddl-auto: update` + 수동 SQL | 환경별 schema drift, 누락된 운영 변경 가능성 | Flyway/Liquibase 도입, 운영은 `validate` |
| 높음 | refresh token endpoint·프론트 갱신 없음 | access token 만료 시 재로그인 필요 | refresh rotation과 폐기 정책 설계 |
| 높음 | WebSocket token을 query string으로 전달 | proxy/access log에 token 노출 가능성 | 짧은 수명의 WS ticket 또는 안전한 handshake 인증 |
| 높음 | WebSocket `allowedOrigins("*")` | 불필요하게 넓은 origin 허용 | 운영 origin allowlist |
| 중간 | 다수 관계가 Long ID이고 FK가 명시적이지 않음 | 고아 데이터·잘못된 ID 연결 가능성 | DB FK·unique constraint 점검과 migration 추가 |
| 중간 | 파일이 단일 호스트 로컬 볼륨 | 수평 확장·복구·서버 이전 어려움 | S3 호환 object storage + CDN |
| 중간 | AI 비동기 동기화 실패 후 영속 retry queue 없음 | DB와 AI index 일시 불일치 | outbox/queue와 재처리 job |
| 중간 | 홈 주간 PICK이 앱에 하드코딩 | 운영 변경마다 앱 심사·업데이트 필요 | 백엔드 banner API 또는 CMS |
| 중간 | 프론트 자동 테스트·CI workflow 없음 | 회귀 오류와 빌드 실패를 늦게 발견 | typecheck, lint, component/E2E CI |
| 중간 | `dev`와 `dev-test` push가 같은 배포 workflow를 실행 | 브랜치별 환경 경계가 불명확 | environment, approval, secret 분리 |
| 낮음 | 앱 버전이 `package.json`과 `app.config.ts`에 분산 | 릴리스 버전 혼동 | 단일 버전 source와 자동 증가 |

### 11.3 DB ID를 직접 바꿀 때의 영향

숙소·공고 ID는 이미지, 객실, 파티, 리뷰, 찜, 채팅, 알림 등 여러 테이블이 값으로 참조한다. 기존 ID를 변경하거나 재사용하면 관계가 끊기거나 과거 데이터가 새 리소스에 잘못 연결될 수 있다. 화면 목적지 변경은 DB primary key 조작보다 프론트 route ID 또는 백엔드에서 내려주는 콘텐츠 설정을 변경하는 것이 안전하다.

## 12. 기능 변경 시 확인할 위치

| 변경 종류 | 프론트 확인 위치 | 백엔드 확인 위치 | 추가 확인 |
|---|---|---|---|
| 화면·라우팅 | `app`, `src/components` | - | 딥링크와 typed route |
| API 계약 | `src/types`, `src/services`, `src/hooks` | controller DTO, service | Swagger, optional auth |
| 목록 필터·정렬 | 화면 filter와 query key | QueryDSL repository | enum 값과 DB migration |
| 로그인 | login hooks, SecureStore, Axios | `oauth2`, `UserIdResolver` | provider redirect URI |
| 지도 | map 화면·네이티브 plugin | `map` proxy, map DTO | Naver 앱 package/signature 등록 |
| 채팅 | chat hook·WebSocket cache | `chat` REST/WS | nginx WebSocket upgrade |
| 알림 | Expo permission·navigation | `notification` | EAS project ID, device token |
| AI 챗봇 | AI 탭과 service | `ai` gateway/history | AI server와 `AI_DATA_KEY` |
| 리뷰 분석 | 리뷰 UI·report modal | `review.analysis` | review AI server와 cache |
| 이미지 | picker·upload service | ImageService | 공유 volume과 nginx location |
| 앱 버전 | `app.config.ts`, `eas.json` | - | Play Console versionCode |
| DB schema | FE enum/type 영향 | entity + `db/manual` SQL | 운영 DB 적용 이력 |

## 13. 문서 유지 원칙

- 프레임워크나 의존성 버전은 `package.json`, `build.gradle`을 최종 기준으로 한다.
- 앱 version/build number는 `app.config.ts`를 기준으로 한다.
- endpoint는 Controller annotation과 Swagger를 기준으로 한다.
- DB 구조는 Entity만 보지 말고 운영 migration 적용 이력과 함께 확인한다.
- 운영 Docker/nginx 구성은 배포 호스트의 `/Users/brains/guesthouse/jeju` 파일이 최종 기준이다.
- 새 외부 서비스, 환경변수, 데이터 저장소, 비동기 흐름을 추가하면 이 문서의 시스템 도식과 위험 항목도 함께 갱신한다.

## 14. 관련 문서

- 프론트 상세: `Geharbang-FE/ARCHITECTURE.md`
- 프론트 실행: `Geharbang-FE/README.md`
- 백엔드 상세와 전체 API: `Geharbang-BE/ARCHITECTURE.md`
- 백엔드 실행: `Geharbang-BE/README.md`
- AI·리뷰 작업 기록: 각 저장소의 `REVIEW_AI_WORK_LOG.md`
- 백엔드 수동 DB 변경: `Geharbang-BE/src/main/resources/db/manual/`
