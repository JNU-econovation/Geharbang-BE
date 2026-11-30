package guesthouse.user.repository;

import guesthouse.user.domain.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * 회원 데이터를 조회하고 저장한다. 쿼리별 조건은 아래 메서드 선언을 참고한다.
 */
public interface UserRepository extends JpaRepository<User, Long> {

}
