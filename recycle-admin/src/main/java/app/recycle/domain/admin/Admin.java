package app.recycle.domain.admin;

import app.recycle.core.entity.AuditEntity;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.BatchSize;
import org.hibernate.annotations.Comment;
import org.hibernate.annotations.SQLRestriction;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Set;

@Entity
@Table(uniqueConstraints = @UniqueConstraint(columnNames = "loginId"))
@Comment("어드민 사용자 테이블")
@Getter
@Setter
@NoArgsConstructor
@SQLRestriction(value = "is_deleted = false")
public class Admin extends AuditEntity {

    public Admin(String id) {
        this.id = id;
    }

    public Admin(String id, String password, String email, LocalDateTime passwordUpdatedAt,
                 Boolean accountDisabled, Integer loginFailCnt, Boolean accountLocked) {
        this.id = id;
        this.loginId = id;
        this.password = password;
        this.email = email;
        this.passwordChangedAt = passwordUpdatedAt != null ? passwordUpdatedAt.toLocalDate() : null;
        this.accountDisabled = accountDisabled;
        this.loginFailCount = loginFailCnt;
        this.accountLock = accountLocked;
    }

    public Integer getLoginFailCnt() {
        return this.loginFailCount;
    }

    public LocalDateTime getPasswordUpdatedAt() {
        return this.passwordChangedAt != null ? this.passwordChangedAt.atStartOfDay() : null;
    }

    public Boolean getAccountLocked() {
        return this.accountLock;
    }

    @Id
    @Comment("관리자 아이디")
    private String id;

    @Column(nullable = false, unique = true)
    @Comment("로그인 아이디")
    private String loginId;

    @Column
    @Comment("패스워드")
    private String password;

    @Column
    @Comment("닉네임")
    private String nickname;

    @Column
    @Comment("이메일")
    private String email;

    @Column
    @Comment("비밀번호 변경일")
    private LocalDate passwordChangedAt;

    @Column
    @Comment("비활성화 여부")
    private Boolean accountDisabled;

    @Column
    @Comment("로그인 실패횟수")
    private Integer loginFailCount;

    @Column
    @Comment("잠금 여부")
    private Boolean accountLock;

    @OneToMany(mappedBy = "admin")
    @BatchSize(size = 100)
    private Set<AdminRole> adminRoles;
}
