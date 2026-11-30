package guesthouse.application.repository;

import guesthouse.application.domain.model.Application;
import guesthouse.user.domain.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * 지원서 데이터를 조회하고 저장한다. 쿼리별 조건은 아래 메서드 선언을 참고한다.
 */
@Repository
public interface ApplicationRepository extends JpaRepository<Application, Long> {
    Boolean existsByUserId(Long userId);

    Optional<Application> findByUserId(Long userId);
}
