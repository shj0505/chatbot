package app.recycle.domain.chatbotintent;

import app.recycle.core.entity.AuditEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.Comment;
import org.hibernate.annotations.SQLRestriction;

@Entity
@Table(name = "chatbot_intent")
@Comment("챗봇 인텐트 정의 테이블")
@Getter
@Setter
@NoArgsConstructor
@SQLRestriction("is_deleted = false")
public class ChatbotIntent extends AuditEntity {

    @Id
    @Column(name = "intent_code", length = 50)
    @Comment("인텐트 코드 (ORDER_INQUIRY 등)")
    private String intentCode;

    @Column(name = "intent_name", length = 100)
    @Comment("인텐트명 (한글)")
    private String intentName;

    @Column(name = "action_type", length = 20)
    @Comment("기본 분기 유형 (PASS_THROUGH / DATA_TRANSFORM / AUTO_EXECUTE / CONFIRM_EXECUTE)")
    private String actionType;

    @Column(name = "template_id")
    @Comment("전용 프롬프트 템플릿 ID (NULL=공통 프롬프트 사용)")
    private Long templateId;

    @Column(name = "use_yn")
    @Comment("사용 여부")
    private Boolean useYn = true;
}
