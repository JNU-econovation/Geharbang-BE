package guesthouse.guestHousePost.repository;

import guesthouse.guestHousePost.domain.model.Party;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 파티 데이터를 조회하고 저장한다. 쿼리별 조건은 아래 메서드 선언을 참고한다.
 */
@Repository
public interface PartyRepository extends JpaRepository<Party,Long> {
    List<Party> findByGuestHousePostId(Long guestHousePostId);

    void deleteByGuestHousePostId(Long guestHousePostId);
}
