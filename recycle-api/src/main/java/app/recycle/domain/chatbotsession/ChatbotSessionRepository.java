package app.recycle.domain.chatbotsession;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ChatbotSessionRepository extends JpaRepository<ChatbotSession, String>, JpaSpecificationExecutor<ChatbotSession> {

    @Modifying
    @Query("UPDATE ChatbotSession e SET e.isDeleted = true, e.deletedAt = CURRENT_TIMESTAMP, e.deletedBy = :deletedBy WHERE e.sessionId IN (:ids)")
    void softDeleteAllByIds(String deletedBy, List<String> ids);
}
