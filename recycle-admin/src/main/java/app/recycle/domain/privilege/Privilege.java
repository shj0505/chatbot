package app.recycle.domain.privilege;

import app.recycle.core.entity.AuditEntity;
import app.recycle.core.enums.AppType;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.Comment;
import org.hibernate.annotations.SQLRestriction;

@Entity
@Comment("권한 테이블")
@Getter
@Setter
@NoArgsConstructor
@SQLRestriction(value = "is_deleted = false")
public class Privilege extends AuditEntity {

    public Privilege(String id) {
        this.id = id;
    }

    public Privilege(String id, String description, AppType appType, Integer orderNo) {
        this.id = id;
        this.description = description;
        this.appType = appType;
        this.orderNo = orderNo;
    }

    @Id
    @Comment("권한 ID")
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
}
