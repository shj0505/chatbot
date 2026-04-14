package app.recycle.domain.{{featureName}};

import app.recycle.core.entity.AuditEntity;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.Comment;
import org.hibernate.annotations.SQLRestriction;

/**
 * {{EntityName}} 엔티티
 * 테이블: chatbot_{{table_name}}
 */
@Entity
@Table(name = "chatbot_{{table_name}}")
@Comment("{{EntityName}} 테이블")
@Getter
@Setter
@NoArgsConstructor
@SQLRestriction("is_deleted = false")
public class {{EntityName}} extends AuditEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Comment("고유 ID")
    private Long id;

    // ── 아래부터 도메인 필드 추가 ──────────────────────────

    // 예시: 코드 필드 (필수, 고유)
    // @Column(nullable = false, unique = true, length = 50)
    // @Comment("{{EntityName}} 코드")
    // private String code;

    // 예시: 이름 필드 (필수)
    // @Column(nullable = false, length = 100)
    // @Comment("{{EntityName}} 이름")
    // private String name;

    // 예시: 상태 필드 (Enum)
    // @Enumerated(EnumType.STRING)
    // @Column(nullable = false, length = 30)
    // @Comment("상태")
    // private {{EnumName}} status;

    // 예시: 설명 필드 (선택)
    // @Column(length = 500)
    // @Comment("설명")
    // private String description;

    // 예시: 순서 필드 (선택)
    // @Column
    // @Comment("정렬 순서")
    // private Integer sortOrder = 0;

    // ── 소프트 삭제 편의 메서드 ───────────────────────────

    /**
     * 소프트 삭제 처리
     * @param deletedBy 삭제자 아이디
     */
    public void softDelete(String deletedBy) {
        this.setIsDeleted(true);
        this.setDeletedBy(deletedBy);
        this.setDeletedAt(java.time.LocalDateTime.now());
    }
}
