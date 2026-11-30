package guesthouse.staffrecruitment.repository;

import guesthouse.staffrecruitment.domain.model.StaffRecruitment;
import guesthouse.staffrecruitment.domain.vo.Status;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 스텝 공고 데이터를 조회하고 저장한다. 쿼리별 조건은 아래 메서드 선언을 참고한다.
 */
@Repository
public interface StaffRecruitmentRepository extends JpaRepository<StaffRecruitment, Long>, StaffRecruitmentCustomRepository {

    List<StaffRecruitment> findByOwnerId(Long userId);

    List<StaffRecruitment> findByStatusOrderByIdDesc(Status status);

    boolean existsByOwnerIdAndId(Long userId, Long staffRecruitmentId);
}
