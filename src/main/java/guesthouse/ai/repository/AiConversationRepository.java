package guesthouse.ai.repository;

import guesthouse.ai.domain.AiConversation;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

/**
 * AI 대화 데이터를 조회하고 저장한다. 쿼리별 조건은 아래 메서드 선언을 참고한다.
 */
public interface AiConversationRepository extends JpaRepository<AiConversation, Long> {

    List<AiConversation> findAllByUserIdOrderByUpdatedAtDesc(Long userId);

    Optional<AiConversation> findBySessionIdAndUserId(String sessionId, Long userId);
}
