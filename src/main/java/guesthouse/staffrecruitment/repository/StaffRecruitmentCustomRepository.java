package guesthouse.staffrecruitment.repository;

import guesthouse.staffrecruitment.domain.model.StaffRecruitment;
import guesthouse.staffrecruitment.domain.vo.Region;
import guesthouse.staffrecruitment.domain.vo.StaffRecruitmentFilter;
import org.springframework.data.domain.Pageable;

import java.util.List;

/**
 * 스텝 공고 데이터를 조회하고 저장한다. 쿼리별 조건은 아래 메서드 선언을 참고한다.
 */
public interface StaffRecruitmentCustomRepository {
    List<StaffRecruitment> searchByFilter(Pageable pageable, StaffRecruitmentFilter staffRecruitmentFilter);

    List<StaffRecruitment> findRandom(int count, Region region);
}

