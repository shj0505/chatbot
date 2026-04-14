package app.recycle.domain.chatbotsession;

import app.recycle.core.entity.AuditEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.Comment;
import org.hibernate.annotations.SQLRestriction;

import java.time.LocalDateTime;

@Entity
@Table(name = "chatbot_session")
@Comment("챗봇 대화 세션 테이블")
@Getter
@Setter
@NoArgsConstructor
@SQLRestriction("is_deleted = false")
public class ChatbotSession extends AuditEntity {

    @Id
    @Column(name = "session_id", length = 50)
    @Comment("세션 ID (sess_...)")
    private String sessionId;

    @Column(name = "user_id", length = 50)
    @Comment("사용자 고유 ID")
    private String userId;

    @Column(name = "last_message_at")
    @Comment("최종 대화 일시")
    private LocalDateTime lastMessageAt;

    @Column(name = "status", length = 10)
    @Comment("상태 (ACTIVE / EXPIRED)")
    private String status = "ACTIVE";
}
