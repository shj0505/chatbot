package app.recycle.domain.chatbotactionlog;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ChatbotActionLogRepository extends JpaRepository<ChatbotActionLog, Long>, JpaSpecificationExecutor<ChatbotActionLog> {

    List<ChatbotActionLog> findAllBySessionIdOrderByCreatedAtAsc(String sessionId);

    List<ChatbotActionLog> findAllByChatbotMessageId(Long chatbotMessageId);
}
