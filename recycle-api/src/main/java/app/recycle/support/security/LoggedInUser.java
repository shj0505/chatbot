package app.recycle.support.security;

import app.recycle.core.enums.AppType;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.Comment;

import java.time.LocalDateTime;

@Comment("로그인한 사용자 정보")
@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class LoggedInUser {

    @Id
    @Column(nullable = false, length = 36)
    @Comment("아이디")
    private String id;

    @Column
    @Comment("앱 타입")
    @Enumerated(EnumType.STRING)
    private AppType appType;

    @Column
    @Comment("로그인 아이디")
    private String loginId;

    @Column
    @Comment("접속 아이피")
    private String clientIP;

    @Column
    @Comment("마지막 로그인 날짜")
    private LocalDateTime lastLoggedInAt;
}
