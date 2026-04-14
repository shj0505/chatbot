package app.recycle.domain.apiclient;

import app.recycle.domain.apiclient.dto.ApiClientRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ApiClientService {

    private final ApiClientRepository apiClientRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final TokenBlacklistRepository tokenBlacklistRepository;
    private final ApiAuditLogRepository apiAuditLogRepository;
    private final BCryptPasswordEncoder passwordEncoder;

    /**
     * API Client 단건 조회
     */
    public Optional<ApiClient> getById(String id) {
        return apiClientRepository.findById(id);
    }

    /**
     * API Client 단건 조회 (clientId로)
     */
    public Optional<ApiClient> getByClientId(String clientId) {
        return apiClientRepository.findByClientId(clientId);
    }

    /**
     * API Client 목록 조회 (페이징)
     */
    public Page<ApiClient> getAll(Pageable pageable) {
        return apiClientRepository.findAll(pageable);
    }

    /**
     * API Client 목록 조회 (조건 + 페이징)
     */
    public Page<ApiClient> getAll(Specification<ApiClient> spec, Pageable pageable) {
        return apiClientRepository.findAll(spec, pageable);
    }

    /**
     * API Client 생성
     */
    @Transactional
    public ApiClientCreateResult create(ApiClientRequest request) {
        if (apiClientRepository.existsByClientId(request.getClientId())) {
            throw new IllegalArgumentException("이미 존재하는 Client ID입니다: " + request.getClientId());
        }

        // 시크릿 키 생성
        String rawSecret = generateClientSecret();

        ApiClient client = new ApiClient();
        client.setId(UUID.randomUUID().toString());
        client.setClientId(request.getClientId());
        client.setClientSecret(passwordEncoder.encode(rawSecret));
        client.setName(request.getName());
        client.setDescription(request.getDescription());
        client.setRoles(request.getRoles());
        client.setAllowedIps(request.getAllowedIps());
        client.setDailyRateLimit(request.getDailyRateLimit() != null ? request.getDailyRateLimit() : 0);
        client.setMinuteRateLimit(request.getMinuteRateLimit() != null ? request.getMinuteRateLimit() : 0);
        client.setStatus("ACTIVE");
        client.setCreatedBy(getCurrentUserId());

        ApiClient saved = apiClientRepository.save(client);
        log.info("Created API Client: {} by {}", request.getClientId(), getCurrentUserId());

        // 원본 시크릿은 한 번만 반환 (생성 시에만)
        return new ApiClientCreateResult(saved, rawSecret);
    }

    /**
     * API Client 수정
     */
    @Transactional
    public ApiClient update(String id, ApiClientRequest request) {
        ApiClient client = apiClientRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 API Client입니다: " + id));

        if (StringUtils.hasText(request.getName())) {
            client.setName(request.getName());
        }
        if (request.getDescription() != null) {
            client.setDescription(request.getDescription());
        }
        if (StringUtils.hasText(request.getRoles())) {
            client.setRoles(request.getRoles());
        }
        if (request.getAllowedIps() != null) {
            client.setAllowedIps(request.getAllowedIps());
        }
        if (request.getDailyRateLimit() != null) {
            client.setDailyRateLimit(request.getDailyRateLimit());
        }
        if (request.getMinuteRateLimit() != null) {
            client.setMinuteRateLimit(request.getMinuteRateLimit());
        }
        client.setUpdatedBy(getCurrentUserId());

        log.info("Updated API Client: {} by {}", client.getClientId(), getCurrentUserId());
        return apiClientRepository.save(client);
    }

    /**
     * API Client 삭제
     */
    @Transactional
    public void delete(List<String> ids) {
        for (String id : ids) {
            ApiClient client = apiClientRepository.findById(id).orElse(null);
            if (client != null) {
                // 관련 토큰 삭제
                refreshTokenRepository.deleteByClientId(client.getClientId());
                apiClientRepository.delete(client);
                log.info("Deleted API Client: {} by {}", client.getClientId(), getCurrentUserId());
            }
        }
    }

    /**
     * 상태 변경
     */
    @Transactional
    public void updateStatus(String id, String status) {
        ApiClient client = apiClientRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 API Client입니다: " + id));

        apiClientRepository.updateStatus(id, status);
        log.info("Updated API Client status: {} -> {} by {}", client.getClientId(), status, getCurrentUserId());

        // BLOCKED 상태로 변경 시 모든 리프레시 토큰 삭제
        if ("BLOCKED".equals(status)) {
            refreshTokenRepository.deleteByClientId(client.getClientId());
        }
    }

    /**
     * 시크릿 재발급
     */
    @Transactional
    public String resetClientSecret(String id) {
        ApiClient client = apiClientRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 API Client입니다: " + id));

        String rawSecret = generateClientSecret();
        apiClientRepository.updateClientSecret(id, passwordEncoder.encode(rawSecret));

        // 기존 리프레시 토큰 모두 무효화
        refreshTokenRepository.deleteByClientId(client.getClientId());

        log.info("Reset client secret for: {} by {}", client.getClientId(), getCurrentUserId());
        return rawSecret;
    }

    /**
     * Audit Log 목록 조회
     */
    public Page<ApiAuditLog> getAuditLogs(Pageable pageable) {
        return apiAuditLogRepository.findAll(pageable);
    }

    /**
     * Audit Log 목록 조회 (조건)
     */
    public Page<ApiAuditLog> getAuditLogs(Specification<ApiAuditLog> spec, Pageable pageable) {
        return apiAuditLogRepository.findAll(spec, pageable);
    }

    /**
     * 클라이언트별 통계
     */
    public ClientStats getClientStats(String clientId) {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime dayAgo = now.minusDays(1);

        long totalCalls = apiAuditLogRepository.countByClientIdSince(clientId, dayAgo);
        long errorCalls = apiAuditLogRepository.countErrorsByClientIdSince(clientId, dayAgo);
        long activeTokens = refreshTokenRepository.countByClientId(clientId);

        return new ClientStats(totalCalls, errorCalls, activeTokens);
    }

    private String generateClientSecret() {
        SecureRandom random = new SecureRandom();
        byte[] bytes = new byte[32];
        random.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    private String getCurrentUserId() {
        try {
            return SecurityContextHolder.getContext().getAuthentication().getName();
        } catch (Exception e) {
            return "SYSTEM";
        }
    }

    // 결과 클래스
    public record ApiClientCreateResult(ApiClient client, String rawSecret) {}
    public record ClientStats(long totalCalls, long errorCalls, long activeTokens) {}
}
