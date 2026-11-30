package guesthouse.staffrecruitment.repository;

import guesthouse.staffrecruitment.domain.model.StaffRecruitmentQuestion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.List;

/**
 * 공고 질문 데이터를 조회하고 저장한다. 쿼리별 조건은 아래 메서드 선언을 참고한다.
 */
@Repository
public interface StaffRecruitmentQuestionsRepository extends JpaRepository<StaffRecruitmentQuestion, Long> {

    Optional<StaffRecruitmentQuestion> findByIdAndStaffRecruitmentId(Long staffRecruitmentQuestionId, Long staffRecruitmentId);

    Boolean existsByStaffRecruitmentId(Long recruitmentId);
  
    List<StaffRecruitmentQuestion> findAllByStaffRecruitmentId(Long id);

    void deleteByStaffRecruitmentId(Long staffRecruitmentId);
}
