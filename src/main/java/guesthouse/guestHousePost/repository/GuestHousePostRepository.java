package guesthouse.guestHousePost.repository;

import guesthouse.guestHousePost.domain.model.GuestHousePost;
import guesthouse.guestHousePost.domain.vo.Status;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 숙소 게시글 데이터를 조회하고 저장한다. 쿼리별 조건은 아래 메서드 선언을 참고한다.
 */
@Repository
public interface GuestHousePostRepository extends JpaRepository<GuestHousePost, Long>, GuestHousePostCustomRepository {

    List<GuestHousePost> findByOwnerId(Long ownerId);

    List<GuestHousePost> findByStatusOrderByIdDesc(Status status);

    boolean existsByOwnerIdAndId(Long userId, Long guestHousePostId);
}
