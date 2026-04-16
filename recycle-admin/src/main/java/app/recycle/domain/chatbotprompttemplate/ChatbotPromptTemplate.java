package app.recycle.domain.chatbotprompttemplate;

import app.recycle.core.entity.AuditEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.Comment;
import org.hibernate.annotations.SQLRestriction;

@Entity
@Table(name = "chatbot_prompt_template")
@Comment("챗봇 프롬프트 템플릿 테이블")
@Getter
@Setter
@NoArgsConstructor
@SQLRestriction("is_deleted = false")
public class ChatbotPromptTemplate extends AuditEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Comment("고유 ID")
    private Long id;

    @Column(name = "template_code", length = 50)
    @Comment("템플릿 코드 (사람이 식별하는 비즈니스 코드)")
    private String templateCode;

    @Column(name = "system_prompt", columnDefinition = "TEXT")
    @Comment("LLM 시스템 프롬프트")
    private String systemPrompt;

    @Column(name = "version")
    @Comment("버전")
    private Integer version = 1;

    @Column(name = "is_active")
    @Comment("활성화 여부")
    private Boolean isActive = true;
}
