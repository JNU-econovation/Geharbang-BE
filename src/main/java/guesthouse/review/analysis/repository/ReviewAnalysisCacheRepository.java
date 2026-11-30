package guesthouse.review.analysis.repository;

import guesthouse.review.analysis.domain.ReviewAnalysisCache;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * 리뷰 분석 캐시 데이터를 조회하고 저장한다. 쿼리별 조건은 아래 메서드 선언을 참고한다.
 */
public interface ReviewAnalysisCacheRepository extends JpaRepository<ReviewAnalysisCache, Long> {
}
