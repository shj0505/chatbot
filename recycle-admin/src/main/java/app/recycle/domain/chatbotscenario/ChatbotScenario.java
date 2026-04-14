package app.recycle.domain.chatbotscenario;

import app.recycle.core.entity.AuditEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.Comment;
import org.hibernate.annotations.SQLRestriction;

@Entity
@Table(name = "chatbot_scenario")
@Comment("챗봇 시나리오 문구 테이블")
@Getter
@Setter
@NoArgsConstructor
@SQLRestriction("is_deleted = false")
public class ChatbotScenario extends AuditEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Comment("고유 ID")
    private Long id;

    @Column(name = "intent_code", length = 50, nullable = false)
    @Comment("인텐트 코드")
    private String intentCode;

    @Column(name = "content", columnDefinition = "TEXT")
    @Comment("응답 템플릿/고정 문구 (A유형 주로 사용)")
    private String content;

    @Column(name = "version")
    @Comment("버전")
    private Integer version = 1;

    @Column(name = "is_active")
    @Comment("활성화 여부")
    private Boolean isActive = true;
}
