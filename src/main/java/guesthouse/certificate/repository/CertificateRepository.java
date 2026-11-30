package guesthouse.certificate.repository;

import guesthouse.certificate.domain.model.Certificate;
import guesthouse.certificate.domain.vo.Status;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 사장님 인증 데이터를 조회하고 저장한다. 쿼리별 조건은 아래 메서드 선언을 참고한다.
 */
@Repository
public interface CertificateRepository extends JpaRepository<Certificate,Long> {
    Boolean existsByUserIdAndStatus(Long userId, Status status);

    List<Certificate> findByUserId(Long userId);
}
