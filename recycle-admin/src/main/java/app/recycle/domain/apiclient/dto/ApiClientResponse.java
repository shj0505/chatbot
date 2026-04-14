package app.recycle.domain.apiclient.dto;

import app.recycle.domain.apiclient.ApiClient;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class ApiClientResponse {

    private String id;
    private String clientId;
    private String name;
    private String description;
    private String status;
    private String roles;
    private String allowedIps;
    private Integer dailyRateLimit;
    private Integer minuteRateLimit;
    private LocalDateTime lastAccessAt;
    private LocalDateTime createdAt;
    private String createdBy;
    private LocalDateTime updatedAt;
    private String updatedBy;

    // 생성 시에만 사용 (1회 표시)
    private String clientSecret;

    public static ApiClientResponse from(ApiClient client) {
        return ApiClientResponse.builder()
                .id(client.getId())
                .clientId(client.getClientId())
                .name(client.getName())
                .description(client.getDescription())
                .status(client.getStatus())
                .roles(client.getRoles())
                .allowedIps(client.getAllowedIps())
                .dailyRateLimit(client.getDailyRateLimit())
                .minuteRateLimit(client.getMinuteRateLimit())
                .lastAccessAt(client.getLastAccessAt())
                .createdAt(client.getCreatedAt())
                .createdBy(client.getCreatedBy())
                .updatedAt(client.getUpdatedAt())
                .updatedBy(client.getUpdatedBy())
                .build();
    }

    public static ApiClientResponse simpleFrom(ApiClient client) {
        return ApiClientResponse.builder()
                .id(client.getId())
                .clientId(client.getClientId())
                .name(client.getName())
                .status(client.getStatus())
                .roles(client.getRoles())
                .lastAccessAt(client.getLastAccessAt())
                .createdAt(client.getCreatedAt())
                .build();
    }

    public static ApiClientResponse withSecret(ApiClient client, String rawSecret) {
        ApiClientResponse response = from(client);
        response.setClientSecret(rawSecret);
        return response;
    }
}
