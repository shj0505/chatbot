package app.recycle.domain.chatbotintent;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ChatbotIntentRepository extends JpaRepository<ChatbotIntent, String>, JpaSpecificationExecutor<ChatbotIntent> {

    @Modifying
    @Query("UPDATE ChatbotIntent e SET e.isDeleted = true, e.deletedAt = CURRENT_TIMESTAMP, e.deletedBy = :deletedBy WHERE e.intentCode IN (:ids)")
    void softDeleteAllByIds(String deletedBy, List<String> ids);
}
