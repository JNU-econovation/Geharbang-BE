# 남은 작업

현재 동작은 [아키텍처](../ARCHITECTURE.md)와 Swagger를 기준으로 한다. 아래 항목은 출시 완료 기능이 아니다.

## 검증 대기

- 새 iOS 빌드에서 Apple 가입·재로그인·사용자 취소·회원 탈퇴·재가입 확인
- 새 Android 빌드에서 Google·카카오 로그인 및 탈퇴 UI 확인
- 이미지 AI·스텝 공고·제주 관광·서비스 안내·대화 복원의 운영 회귀 검증 확대

## 추가 설계 필요

- Apple 철회 성공 후 DB 실패 등 외부 API와 DB 사이의 복구 절차
- 소유자가 없는 구형 미제출 서류·백업 보존 정책
- 앱 자체 refresh token rotation과 폐기 정책. Apple refresh token과 별개다.
- AI 추천 카드, 검색 근거 로그, 플랫폼 공통 인사이트

카드·검색 로그·분석용 추가 테이블은 아직 구현된 것으로 안내하지 않는다.
이전의 상세 구상은 [통합 전 아키텍처 기록](../archive/2026-11-30/ARCHITECTURE_BE_PRE_CONSOLIDATION.md)에 보존했다.
