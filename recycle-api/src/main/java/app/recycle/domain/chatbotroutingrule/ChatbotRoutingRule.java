package app.recycle.domain.chatbotroutingrule;

import app.recycle.core.entity.AuditEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.Comment;
import org.hibernate.annotations.SQLRestriction;

@Entity
@Table(name = "chatbot_routing_rule")
@Comment("챗봇 라우팅 규칙 테이블")
@Getter
@Setter
@NoArgsConstructor
@SQLRestriction("is_deleted = false")
public class ChatbotRoutingRule extends AuditEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Comment("고유 ID")
    private Long id;

    @Column(name = "intent_code", length = 50, nullable = false)
    @Comment("인텐트 코드")
    private String intentCode;

    @Column(name = "target_type", length = 50)
    @Comment("에이전트 유형 (MOCK / WEBHOOK)")
    private String targetType;

    @Column(name = "target_endpoint", length = 200)
    @Comment("에이전트 엔드포인트 (POC: MOCK, 운영: URL)")
    private String targetEndpoint;

    @Column(name = "priority")
    @Comment("우선순위 (낮을수록 우선)")
    private Integer priority = 0;

    @Column(name = "is_active")
    @Comment("활성화 여부")
    private Boolean isActive = true;
}
