package guesthouse.guestHousePost.repository;

import guesthouse.guestHousePost.domain.model.GuestHousePost;
import guesthouse.guestHousePost.domain.vo.GuestHouseFilter;
import guesthouse.staffrecruitment.domain.vo.Region;
import org.springframework.data.domain.Pageable;

import java.util.List;

/**
 * 숙소 게시글 데이터를 조회하고 저장한다. 쿼리별 조건은 아래 메서드 선언을 참고한다.
 */
public interface GuestHousePostCustomRepository {

    List<GuestHousePost> searchByFilter(Pageable pageable, GuestHouseFilter filter);

    List<GuestHousePost> findRandom(int count, Region region);

}

