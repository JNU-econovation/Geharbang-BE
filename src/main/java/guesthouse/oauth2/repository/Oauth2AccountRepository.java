package guesthouse.oauth2.repository;

import guesthouse.oauth2.domain.model.Oauth2Account;
import guesthouse.oauth2.domain.vo.Provider;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;

/**
 * 소셜 계정 연결 데이터를 조회하고 저장한다. 쿼리별 조건은 아래 메서드 선언을 참고한다.
 */
public interface Oauth2AccountRepository extends JpaRepository<Oauth2Account, Long> {

    java.util.List<Oauth2Account> findByUserId(Long userId);

    @Query("select oa from Oauth2Account oa where oa.socialId = :socialId and oa.provider = :provider")
    Optional<Oauth2Account> findBySocialId(String socialId, Provider provider);

}
