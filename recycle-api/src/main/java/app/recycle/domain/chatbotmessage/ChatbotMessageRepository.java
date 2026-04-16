package app.recycle.domain.chatbotmessage;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ChatbotMessageRepository extends JpaRepository<ChatbotMessage, Long>, JpaSpecificationExecutor<ChatbotMessage> {

    List<ChatbotMessage> findAllBySessionIdOrderByCreatedAtAsc(String sessionId);

    Optional<ChatbotMessage> findByMessageId(String messageId);

    @Modifying
    @Query("UPDATE ChatbotMessage e SET e.isDeleted = true, e.deletedAt = CURRENT_TIMESTAMP, e.deletedBy = :deletedBy WHERE e.id IN (:ids)")
    void softDeleteAllByIds(String deletedBy, List<Long> ids);
}
