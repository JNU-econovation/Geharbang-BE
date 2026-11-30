package guesthouse.application.repository;

import guesthouse.application.domain.model.QuestionAnswer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 질문 답변 데이터를 조회하고 저장한다. 쿼리별 조건은 아래 메서드 선언을 참고한다.
 */
@Repository
public interface QuestionAnswerRepository extends JpaRepository<QuestionAnswer,Long> {

    List<QuestionAnswer> findAllByApplicationRecordId(Long applicationRecordId);
}
