package guesthouse.guestHousePost.repository;

import guesthouse.guestHousePost.domain.model.PartyImage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 파티 이미지 데이터를 조회하고 저장한다. 쿼리별 조건은 아래 메서드 선언을 참고한다.
 */
@Repository
public interface PartyImageRepository extends JpaRepository<PartyImage,Long> {
    List<PartyImage> findByPartyId(Long id);

    void deleteByPartyId(Long id);
}
