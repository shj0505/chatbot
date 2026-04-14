package app.recycle.domain.apiclient;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.Comment;

import java.time.LocalDateTime;

@Entity
@Table(name = "api_audit_log", indexes = {
    @Index(name = "idx_api_audit_log_client_id", columnList = "clientId"),
    @Index(name = "idx_api_audit_log_created_at", columnList = "createdAt"),
    @Index(name = "idx_api_audit_log_uri", columnList = "uri")
})
@Comment("API 감사 로그")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ApiAuditLog {

    @Id
    @Column(nullable = false, length = 36)
    @Comment("고유 아이디")
    private String id;

    @Column(length = 50)
    @Comment("클라이언트 ID")
    private String clientId;

    @Column(nullable = false, length = 10)
    @Comment("HTTP 메서드 (GET, POST, PUT, DELETE)")
    private String httpMethod;

    @Column(nullable = false, length = 500)
    @Comment("요청 URI")
    private String uri;

    @Column(length = 2000)
    @Comment("쿼리 스트링")
    private String queryString;

    @Column
    @Comment("HTTP 상태 코드")
    private Integer statusCode;

    @Column
    @Comment("응답 시간 (ms)")
    private Long durationMs;

    @Column(length = 50)
    @Comment("클라이언트 IP")
    private String clientIp;

    @Column(length = 500)
    @Comment("User Agent")
    private String userAgent;

    @Lob
    @Comment("요청 바디 (선택적)")
    private String requestBody;

    @Lob
    @Comment("응답 바디 (선택적)")
    private String responseBody;

    @Column(length = 1000)
    @Comment("에러 메시지")
    private String errorMessage;

    @Column(nullable = false)
    @Comment("요청 일시")
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }

    public ApiAuditLog(String id, String clientId, String httpMethod, String uri) {
        this.id = id;
        this.clientId = clientId;
        this.httpMethod = httpMethod;
        this.uri = uri;
    }
}
