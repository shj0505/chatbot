package app.recycle.domain.chatbotmessage;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ChatbotMessageRepository extends JpaRepository<ChatbotMessage, Long>, JpaSpecificationExecutor<ChatbotMessage> {

    List<ChatbotMessage> findAllBySessionIdOrderByCreatedAtAsc(String sessionId);

    /**
     * 세션 목록의 마지막 메시지를 배치 조회.
     * 각 sessionId 별로 created_at이 가장 최근인 메시지 1건씩 반환.
     */
    @Query(value = """
            SELECT m.*
            FROM chatbot_message m
            INNER JOIN (
                SELECT session_id, MAX(created_at) AS max_at
                FROM chatbot_message
                WHERE session_id IN (:sessionIds) AND is_deleted = false
                GROUP BY session_id
            ) latest ON m.session_id = latest.session_id AND m.created_at = latest.max_at
            WHERE m.is_deleted = false
            """, nativeQuery = true)
    List<ChatbotMessage> findLastMessagesBySessionIds(@Param("sessionIds") List<String> sessionIds);

    @Modifying
    @Query("UPDATE ChatbotMessage e SET e.isDeleted = true, e.deletedAt = CURRENT_TIMESTAMP, e.deletedBy = :deletedBy WHERE e.id IN (:ids)")
    void softDeleteAllByIds(String deletedBy, List<Long> ids);
}
