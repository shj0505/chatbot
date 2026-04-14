package app.recycle.domain.apiclient;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.Comment;

import java.time.LocalDateTime;

@Entity
@Table(name = "refresh_token", indexes = {
    @Index(name = "idx_refresh_token_client_id", columnList = "clientId"),
    @Index(name = "idx_refresh_token_expires_at", columnList = "expiresAt")
})
@Comment("리프레시 토큰")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class RefreshToken {

    @Id
    @Column(nullable = false, length = 36)
    @Comment("고유 아이디")
    private String id;

    @Column(nullable = false, length = 50)
    @Comment("클라이언트 ID")
    private String clientId;

    @Column(nullable = false, length = 500)
    @Comment("리프레시 토큰")
    private String token;

    @Column(nullable = false)
    @Comment("만료 일시")
    private LocalDateTime expiresAt;

    @Column(nullable = false)
    @Comment("생성 일시")
    private LocalDateTime createdAt;

    @Column(length = 50)
    @Comment("접속 IP")
    private String clientIp;

    @Column(length = 200)
    @Comment("User Agent")
    private String userAgent;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }

    public RefreshToken(String id, String clientId, String token, LocalDateTime expiresAt) {
        this.id = id;
        this.clientId = clientId;
        this.token = token;
        this.expiresAt = expiresAt;
    }

    public boolean isExpired() {
        return LocalDateTime.now().isAfter(expiresAt);
    }
}
