package app.recycle.domain.uicode;

import app.recycle.core.entity.AuditEntity;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.Comment;
import org.hibernate.annotations.SQLRestriction;

import java.util.Set;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Comment("UI 코드 테이블")
@SQLRestriction(value = "is_deleted = false")
public class UICode extends AuditEntity {

    @Id
    @Comment("코드 아이디")
    private String id;

    @Column
    @Comment("부모 아이디")
    private String parentId;

    @Column
    @Comment("정렬순서")
    private Integer orderNo;

    @Column
    @Comment("코드명")
    private String codeText;

    @Column
    @Comment("코드값")
    private String codeValue;

    @Column
    @Comment("메세지 코드")
    private String msgCode;

    @Column
    @Comment("사용여부")
    private Boolean inUse;

    @OneToMany(fetch = FetchType.LAZY, cascade = CascadeType.REMOVE)
    @JoinColumn(name = "parentId", referencedColumnName = "id", insertable = false, updatable = false)
    @OrderBy("orderNo ASC")
    private Set<UICode> children;
}
