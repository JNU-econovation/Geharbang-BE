package guesthouse.ai.repository;

import guesthouse.ai.domain.AiConversationMessage;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * AI 대화 데이터를 조회하고 저장한다. 쿼리별 조건은 아래 메서드 선언을 참고한다.
 */
public interface AiConversationMessageRepository extends JpaRepository<AiConversationMessage, Long> {

    List<AiConversationMessage> findAllByConversationIdOrderByIdAsc(Long conversationId);

    void deleteAllByConversationId(Long conversationId);
}
