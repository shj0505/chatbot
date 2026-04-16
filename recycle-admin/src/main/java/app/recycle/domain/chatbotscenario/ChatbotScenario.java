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

    @Column(name = "scenario_key", length = 100, unique = true)
    @Comment("시나리오 키 (greeting.welcome, nutrition.brand_connect 등 — prefix가 카테고리)")
    private String scenarioKey;

    @Column(name = "category", length = 50)
    @Comment("카테고리 (인사말 / 시스템 / 버튼 / 오류 등)")
    private String category;

    @Column(name = "type", length = 20)
    @Comment("유형 코드 (greeting / sys / btn / err 등)")
    private String type;

    @Column(name = "content", columnDefinition = "TEXT")
    @Comment("응답 템플릿/고정 문구")
    private String content;

    @Column(name = "status", length = 10)
    @Comment("상태 (active / inactive / draft)")
    private String status = "active";
}
