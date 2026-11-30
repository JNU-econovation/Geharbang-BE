package guesthouse.staffrecruitment.repository;

import guesthouse.staffrecruitment.domain.model.StaffRecruitmentImage;
import guesthouse.staffrecruitment.domain.vo.StaffRecruitmentImageType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 스텝 공고 데이터를 조회하고 저장한다. 쿼리별 조건은 아래 메서드 선언을 참고한다.
 */
@Repository
public interface StaffRecruitmentImageRepository extends JpaRepository<StaffRecruitmentImage, Long> {
    List<StaffRecruitmentImage> findByStaffRecruitmentIdAndType(Long recruitmentId, StaffRecruitmentImageType staffRecruitmentImageType);

    default StaffRecruitmentImage getRepresentativeImageByStaffRecruitmentId(Long staffRecruitmentId) {
        return findByStaffRecruitmentIdAndIndexAndType(staffRecruitmentId, 0, StaffRecruitmentImageType.대표이미지);
    }

    StaffRecruitmentImage findByStaffRecruitmentIdAndIndexAndType(Long staffRecruitmentId, int index, StaffRecruitmentImageType type);

    void deleteByStaffRecruitmentId(Long staffRecruitmentId);
}
