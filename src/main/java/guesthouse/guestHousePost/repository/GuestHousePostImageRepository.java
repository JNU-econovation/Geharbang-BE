package guesthouse.guestHousePost.repository;

import guesthouse.guestHousePost.domain.model.GuestHousePostImage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 숙소 게시글 데이터를 조회하고 저장한다. 쿼리별 조건은 아래 메서드 선언을 참고한다.
 */
@Repository
public interface GuestHousePostImageRepository extends JpaRepository<GuestHousePostImage, Long> {

    default GuestHousePostImage getFirstImageByGuestHousePostId(Long guestHousePostId) {
        return findByGuestHousePostIdAndIndex(guestHousePostId, 0);
    }

    GuestHousePostImage findByGuestHousePostIdAndIndex(Long staffRecruitmentId, int index);

    List<GuestHousePostImage> findByGuestHousePostId(Long guestHousePostId);

    void deleteByGuestHousePostId(Long guestHousePostId);
}
