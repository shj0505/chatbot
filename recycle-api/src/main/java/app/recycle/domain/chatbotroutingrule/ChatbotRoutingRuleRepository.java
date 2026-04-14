package app.recycle.domain.chatbotroutingrule;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ChatbotRoutingRuleRepository extends JpaRepository<ChatbotRoutingRule, Long>, JpaSpecificationExecutor<ChatbotRoutingRule> {

    List<ChatbotRoutingRule> findAllByIntentCodeAndIsActiveTrueOrderByPriorityAsc(String intentCode);

    @Modifying
    @Query("UPDATE ChatbotRoutingRule e SET e.isDeleted = true, e.deletedAt = CURRENT_TIMESTAMP, e.deletedBy = :deletedBy WHERE e.id IN (:ids)")
    void softDeleteAllByIds(String deletedBy, List<Long> ids);
}
