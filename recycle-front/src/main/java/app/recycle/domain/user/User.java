package app.recycle.domain.user;

import app.recycle.core.entity.AuditEntity;
import app.recycle.core.enums.SignUpType;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.BatchSize;
import org.hibernate.annotations.Comment;
import org.hibernate.annotations.SQLRestriction;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

@Entity
@Table(name = "front_user")
@Comment("사용자 테이블")
@Getter
@Setter
@NoArgsConstructor
@SQLRestriction(value = "is_deleted = false")
public class User extends AuditEntity {

    public User(String id) {
        this.id = id;
    }

    public User(
            String id,
            String password,
            String email,
            String nickname,
            SignUpType signUpType,
            LocalDateTime passwordUpdatedAt,
            Boolean accountDisabled,
            Integer loginFailCnt,
            Boolean accountLocked) {
        this.id = id;
        this.password = password;
        this.email = email;
        this.nickname = nickname;
        this.signUpType = signUpType;
        this.passwordUpdatedAt = passwordUpdatedAt;
        this.accountDisabled = accountDisabled;
        this.loginFailCnt = loginFailCnt;
        this.accountLocked = accountLocked;
    }

    @Id
    @Comment("계정 아이디")
    private String id;

    @Column
    @Comment("패스워드")
    private String password;

    @Column(nullable = false)
    @Comment("이메일")
    private String email;

    @Column(nullable = false)
    @Comment("닉네임")
    private String nickname;

    @Column
    @Enumerated(EnumType.STRING)
    @Comment("회원가입 유형")
    private SignUpType signUpType;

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

    @Column
    @Comment("소셜 로그인 고유 ID")
    private String socialId;

    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true)
    @BatchSize(size = 100)
    private Set<UserRole> userRoles;

}
