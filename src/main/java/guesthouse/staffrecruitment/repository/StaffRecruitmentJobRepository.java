package guesthouse.staffrecruitment.repository;

import guesthouse.staffrecruitment.domain.model.StaffRecruitmentJob;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 공고 업무 데이터를 조회하고 저장한다. 쿼리별 조건은 아래 메서드 선언을 참고한다.
 */
@Repository
public interface StaffRecruitmentJobRepository extends JpaRepository<StaffRecruitmentJob,Long> {
    List<StaffRecruitmentJob> findJobsByStaffRecruitmentId(Long id);

    void deleteByStaffRecruitmentId(Long staffRecruitmentId);
}
