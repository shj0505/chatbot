package app.recycle.domain.admin;

import app.recycle.core.entity.AuditEntity;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.BatchSize;
import org.hibernate.annotations.Comment;
import org.hibernate.annotations.SQLRestriction;

import java.time.LocalDateTime;
import java.util.Set;

@Entity
@Table(uniqueConstraints = @UniqueConstraint(columnNames = "email"))
@Comment("어드민 사용자 테이블")
@Getter
@Setter
@NoArgsConstructor
@SQLRestriction(value = "is_deleted = false")
public class Admin extends AuditEntity {

    public Admin(String id) {
        this.id = id;
    }

    public Admin(
            String id,
            String password,
            String email,
            LocalDateTime passwordUpdatedAt,
            Boolean accountDisabled,
            Integer loginFailCnt,
            Boolean accountLocked) {
        this.id = id;
        this.password = password;
        this.email = email;
        this.passwordUpdatedAt = passwordUpdatedAt;
        this.accountDisabled = accountDisabled;
        this.loginFailCnt = loginFailCnt;
        this.accountLocked = accountLocked;
    }

    @Id
    @Comment("관리자 계정 아이디")
    private String id;

    @Column
    @Comment("패스워드")
    private String password;

    @Column(nullable = false)
    @Comment("이메일")
    private String email;

    @Column(nullable = false)
    @Comment("비밀번호 수정일")
    private LocalDateTime passwordUpdatedAt;

    @Column
    @Comment("비활성화 여부")
    Boolean accountDisabled;

    @Column
    @Comment("로그인 실패횟수")
    Integer loginFailCnt;

    @Column
    @Comment("잠금 여부")
    Boolean accountLocked;

    @OneToMany(mappedBy = "admin")
    @BatchSize(size = 100)
    private Set<AdminRole> adminRoles;
}
