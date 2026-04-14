package app.recycle.domain.apiclient;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.Comment;

import java.time.LocalDateTime;

@Entity
@Table(name = "token_blacklist", indexes = {
    @Index(name = "idx_token_blacklist_token_hash", columnList = "tokenHash"),
    @Index(name = "idx_token_blacklist_expires_at", columnList = "expiresAt")
})
@Comment("토큰 블랙리스트 (로그아웃된 토큰)")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class TokenBlacklist {

    @Id
    @Column(nullable = false, length = 36)
    @Comment("고유 아이디")
    private String id;

    @Column(nullable = false, length = 64)
    @Comment("토큰 해시 (SHA-256)")
    private String tokenHash;

    @Column(nullable = false)
    @Comment("토큰 만료 일시")
    private LocalDateTime expiresAt;

    @Column(nullable = false)
    @Comment("블랙리스트 등록 일시")
    private LocalDateTime createdAt;

    @Column(length = 50)
    @Comment("클라이언트 ID")
    private String clientId;

    @Column(length = 20)
    @Comment("블랙리스트 사유 (LOGOUT, REVOKED, SECURITY)")
    private String reason;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }

    public TokenBlacklist(String id, String tokenHash, LocalDateTime expiresAt, String clientId, String reason) {
        this.id = id;
        this.tokenHash = tokenHash;
        this.expiresAt = expiresAt;
        this.clientId = clientId;
        this.reason = reason;
    }
}
