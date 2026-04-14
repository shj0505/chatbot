package app.recycle.domain.chatbotscenario;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ChatbotScenarioRepository extends JpaRepository<ChatbotScenario, Long>, JpaSpecificationExecutor<ChatbotScenario> {

    Optional<ChatbotScenario> findFirstByIntentCodeAndIsActiveTrueOrderByVersionDesc(String intentCode);

    @Modifying
    @Query("UPDATE ChatbotScenario e SET e.isDeleted = true, e.deletedAt = CURRENT_TIMESTAMP, e.deletedBy = :deletedBy WHERE e.id IN (:ids)")
    void softDeleteAllByIds(String deletedBy, List<Long> ids);
}
