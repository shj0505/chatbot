package app.recycle.domain.role;

import app.recycle.core.entity.AuditEntity;
import app.recycle.core.enums.AppType;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.BatchSize;
import org.hibernate.annotations.Comment;
import org.hibernate.annotations.SQLRestriction;

import java.util.Set;

@Entity
@Comment("역할 테이블")
@Getter
@Setter
@NoArgsConstructor
@SQLRestriction(value = "is_deleted = false")
public class Role extends AuditEntity {

    public Role(String id) {
        this.id = id;
    }

    public Role(String id, String description, AppType appType, Integer orderNo) {
        this.id = id;
        this.description = description;
        this.appType = appType;
        this.orderNo = orderNo;
    }

    @Id
    @Comment("관리자 역할")
    private String id;

    public String getName() {
        return this.id;
    }

    @Column
    @Comment("설명")
    private String description;

    @Column
    @Enumerated(EnumType.STRING)
    private AppType appType;

    @Column
    @Comment("정렬순서")
    private Integer orderNo;

    @OneToMany(mappedBy = "role")
    @BatchSize(size = 100)
    private Set<RolePrivilege> rolePrivileges;
}
