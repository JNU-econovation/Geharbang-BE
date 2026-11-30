package guesthouse.wish.repository;

import guesthouse.wish.domain.model.Wish;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 찜 데이터를 조회하고 저장한다. 쿼리별 조건은 아래 메서드 선언을 참고한다.
 */
@Repository
public interface WishRepository extends JpaRepository<Wish, Long> {
    Boolean existsByUserIdAndStaffRecruitmentId(Long userId, Long staffRecruitmentId);
    Optional<Wish> findByUserIdAndStaffRecruitmentId(Long userId, Long staffRecruitmentId);
    void deleteByUserIdAndStaffRecruitmentId(Long userId, Long staffRecruitmentId);

    Boolean existsByUserIdAndGuestHousePostId(Long userId, Long guestHousePostId);
    Optional<Wish> findByUserIdAndGuestHousePostId(Long userId, Long guestHousePostId);
    void deleteByUserIdAndGuestHousePostId(Long userId, Long guestHousePostId);

    Optional<Wish> findByIdAndUserId(Long id, Long userId);

    List<Wish> findByUserIdAndStaffRecruitmentIdIsNotNullOrderByIdDesc(Long userId, Pageable pageable);

    List<Wish> findByUserIdAndGuestHousePostIdIsNotNullOrderByIdDesc(Long userId, Pageable pageable);
}
