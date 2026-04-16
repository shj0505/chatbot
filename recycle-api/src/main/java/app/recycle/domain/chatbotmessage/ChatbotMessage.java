package app.recycle.domain.chatbotmessage;

import app.recycle.core.entity.AuditEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.Comment;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.annotations.SQLRestriction;
import org.hibernate.type.SqlTypes;

import java.util.Map;

@Entity
@Table(name = "chatbot_message")
@Comment("챗봇 메시지 테이블")
@Getter
@Setter
@NoArgsConstructor
@SQLRestriction("is_deleted = false")
public class ChatbotMessage extends AuditEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Comment("고유 ID")
    private Long id;

    @Column(name = "session_id", length = 50, nullable = false)
    @Comment("세션 ID")
    private String sessionId;

    @Column(name = "message_id", length = 50, unique = true)
    @Comment("메시지 고유 ID (msg_...)")
    private String messageId;

    @Column(name = "role", length = 10)
    @Comment("역할 (USER / ASSISTANT / SYSTEM)")
    private String role;

    @Column(name = "content", columnDefinition = "TEXT")
    @Comment("메시지 본문")
    private String content;

    @Column(name = "intent_code", length = 50)
    @Comment("인텐트 코드 (SYSTEM 메시지는 null)")
    private String intentCode;

    @Column(name = "action_type", length = 20)
    @Comment("분기 유형 (PASS_THROUGH / DATA_TRANSFORM / AUTO_EXECUTE / CONFIRM_EXECUTE)")
    private String actionType;

    @Column(name = "response_status", length = 10)
    @Comment("처리 결과 (SUCCESS / ERROR / TIMEOUT)")
    private String responseStatus;

    @Column(name = "confidence")
    @Comment("AI 신뢰도 0~1")
    private Float confidence;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "slots", columnDefinition = "JSON")
    @Comment("AI가 추출한 파라미터 (JSON)")
    private Map<String, Object> slots;

    @Column(name = "confirm_message", columnDefinition = "TEXT")
    @Comment("D유형 확인 문구 (nullable)")
    private String confirmMessage;
}