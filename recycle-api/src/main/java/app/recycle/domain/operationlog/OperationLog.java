package app.recycle.domain.operationlog;

import app.recycle.core.entity.AuditEntity;
import app.recycle.core.enums.AppType;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.Comment;

@Entity
@Comment("운영 로그 테이블")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class OperationLog extends AuditEntity {

    @Id
    @Column(nullable = false, length = 36)
    @Comment("로그 아이디")
    private String id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Comment("앱 타입")
    private AppType appType;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Comment("운영 타입")
    private OperationLogType operationLogType;

    @Column
    @Comment("피수행자")
    private String targetId;

    @Column
    @Comment("아이피")
    private String ip;

    @Column(length = 1024)
    @Comment("작업 내용")
    private String taskDesc;
}
