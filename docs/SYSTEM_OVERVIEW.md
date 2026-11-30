# 게하르방 전체 시스템

기준: 2026-11-30. 이 문서는 저장소 사이의 연결만 설명한다. 세부 버전은 각 빌드 설정이 기준이다.

| 구성 | 저장소·브랜치 | 책임 |
|---|---|---|
| 모바일·웹 앱 | `Superkid0714/Geharbang-FE`, `develop` | Expo Router·React Native UI, Google·카카오·iOS Apple 인증, 지도·채팅·AI |
| 백엔드 | `JNU-econovation/Geharbang-BE`, `dev` | Java 21·Spring Boot·MySQL, 인증·업무 데이터·파일·외부 AI 게이트웨이 |
| RAG | `Superkid0714/Geharbang-AI`, `rag` | Gemini·Chroma·BGE-M3, 숙소·공고·서비스 안내·제주 관광 검색 |
| 리뷰 분석 | 같은 AI 저장소의 `main` | FastAPI 리뷰 키워드·카테고리·운영자 리포트 |

개인 fork의 FE·AI 변경이 조직 원본에도 전부 반영된 것은 아니다. 최상위 Geharbang 폴더는 독립 Git 저장소가 아니다.

## 운영 연결

앱 → `https://geharbang.org`의 nginx → Spring API 순서다. 채팅 WebSocket도 nginx를 통과한다.
이미지와 인증 서류는 공유 볼륨에서 nginx가 제공한다. Spring·MySQL·AI 컨테이너는 Docker `guesthouse` 네트워크를 사용한다.
내부 RAG 주소는 `http://geharbang-rag-ai:8001`, 리뷰 AI는 `http://geharbang-review-ai:8000`이다.
이 주소를 앱이나 브라우저의 공개 호출 대상으로 사용하지 않는다.

BE의 `dev` push는 GitHub Actions 테스트 후 Mac mini self-hosted runner로 배포한다.
RAG 개인 fork의 CI는 테스트만 실행하며 운영 배포는 현재 서버의 Compose로 수행한다.
모바일 소스 push는 스토어 배포가 아니다. 새 네이티브 설정은 EAS 빌드와 별도 검증이 필요하다.

## 문서 입구

- [백엔드 구조](../ARCHITECTURE.md), [ERD와 처리 흐름](DATA_AND_ARCHITECTURE.md)
- [FE README](https://github.com/Superkid0714/Geharbang-FE/blob/develop/README.md)
- [RAG README](https://github.com/Superkid0714/Geharbang-AI/blob/rag/README.md)
- [리뷰 AI README](https://github.com/Superkid0714/Geharbang-AI/blob/main/README.md)
- [현재 Apple 상태](APPLE_LOGIN.md), [남은 작업](ROADMAP.md)
