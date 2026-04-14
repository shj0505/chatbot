package app.recycle.domain.apiclient;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.Comment;

import java.time.LocalDateTime;

@Entity
@Table(name = "api_client")
@Comment("API 클라이언트 (인증 주체)")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ApiClient {

    @Id
    @Column(nullable = false, length = 36)
    @Comment("고유 아이디")
    private String id;

    @Column(nullable = false, unique = true, length = 50)
    @Comment("클라이언트 ID (로그인용)")
    private String clientId;

    @Column(nullable = false, length = 100)
    @Comment("클라이언트 시크릿 (암호화)")
    private String clientSecret;

    @Column(nullable = false, length = 100)
    @Comment("클라이언트 이름")
    private String name;

    @Column(length = 500)
    @Comment("설명")
    private String description;

    @Column(nullable = false, length = 20)
    @Comment("상태 (ACTIVE, INACTIVE, BLOCKED)")
    private String status = "ACTIVE";

    @Column(length = 500)
    @Comment("허용 역할 (쉼표 구분)")
    private String roles;

    @Column(length = 500)
    @Comment("허용 IP (쉼표 구분, 비어있으면 전체 허용)")
    private String allowedIps;

    @Column
    @Comment("일일 API 호출 제한 (0=무제한)")
    private Integer dailyRateLimit = 0;

    @Column
    @Comment("분당 API 호출 제한 (0=무제한)")
    private Integer minuteRateLimit = 0;

    @Column
    @Comment("마지막 접속 일시")
    private LocalDateTime lastAccessAt;

    @Column(nullable = false)
    @Comment("생성일시")
    private LocalDateTime createdAt;

    @Column(length = 50)
    @Comment("생성자")
    private String createdBy;

    @Column
    @Comment("수정일시")
    private LocalDateTime updatedAt;

    @Column(length = 50)
    @Comment("수정자")
    private String updatedBy;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    public ApiClient(String id, String clientId, String clientSecret, String name) {
        this.id = id;
        this.clientId = clientId;
        this.clientSecret = clientSecret;
        this.name = name;
        this.status = "ACTIVE";
    }

    public boolean isActive() {
        return "ACTIVE".equals(this.status);
    }
}
