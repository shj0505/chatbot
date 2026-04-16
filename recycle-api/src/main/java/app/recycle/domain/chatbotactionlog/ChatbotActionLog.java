package app.recycle.domain.chatbotactionlog;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.Comment;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import org.springframework.data.annotation.CreatedBy;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * 챗봇 API 실행 이력 — Append-only 로그 테이블.
 * 수정·삭제가 없으므로 AuditEntity를 상속하지 않는다 (OperationLog 동일 패턴).
 */
@Entity
@Table(name = "chatbot_action_log")
@Comment("챗봇 API 실행 이력 테이블")
@Getter
@Setter
@NoArgsConstructor
@EntityListeners(AuditingEntityListener.class)
public class ChatbotActionLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Comment("고유 ID")
    private Long id;

    @Column(name = "session_id", length = 50, nullable = false)
    @Comment("세션 ID")
    private String sessionId;

    @Column(name = "chatbot_message_id")
    @Comment("트리거 메시지 ID (chatbot_message.id FK)")
    private Long chatbotMessageId;

    @Column(name = "api_code", length = 50)
    @Comment("호출 API 코드 (get_order_list 등)")
    private String apiCode;

    @Column(name = "action_step", length = 10)
    @Comment("실행 단계 (CONFIRM / EXECUTE)")
    private String actionStep;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "request_data", columnDefinition = "JSON")
    @Comment("요청 파라미터")
    private Map<String, Object> requestData;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "response_data", columnDefinition = "JSON")
    @Comment("응답 데이터")
    private Map<String, Object> responseData;

    @Column(name = "status_code")
    @Comment("HTTP 상태코드")
    private Integer statusCode;

    @Column(name = "elapsed_ms")
    @Comment("소요 시간(ms)")
    private Integer elapsedMs;

    @CreatedDate
    @Column(name = "created_at", updatable = false)
    @Comment("생성일시")
    private LocalDateTime createdAt;

    @CreatedBy
    @Column(name = "created_by", updatable = false, length = 100)
    @Comment("생성자")
    private String createdBy;
}