package app.recycle.core.service;

import app.recycle.core.entity.ApiAuditLog;
import app.recycle.core.repository.ApiAuditLogRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.time.LocalDateTime;
import java.util.UUID;

@Slf4j
@Aspect
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ApiAuditService {

    private final ApiAuditLogRepository apiAuditLogRepository;

    @Value("${api.audit.enabled:true}")
    private boolean auditEnabled;

    @Value("${api.audit.log-request-body:false}")
    private boolean logRequestBody;

    @Value("${api.audit.log-response-body:false}")
    private boolean logResponseBody;

    @Value("${api.audit.retention-days:90}")
    private int retentionDays;

    /**
     * REST Controller 메서드 감사 로깅
     */
    @Around("@within(org.springframework.web.bind.annotation.RestController) && " +
            "!@within(io.swagger.v3.oas.annotations.Hidden)")
    public Object auditApiCall(ProceedingJoinPoint joinPoint) throws Throwable {
        if (!auditEnabled) {
            return joinPoint.proceed();
        }

        long startTime = System.currentTimeMillis();
        HttpServletRequest request = getCurrentRequest();
        HttpServletResponse response = getCurrentResponse();

        String clientId = getClientId();
        String httpMethod = request != null ? request.getMethod() : "UNKNOWN";
        String uri = request != null ? request.getRequestURI() : "UNKNOWN";
        String queryString = request != null ? request.getQueryString() : null;
        String clientIp = getClientIp(request);
        String userAgent = request != null ? request.getHeader("User-Agent") : null;

        ApiAuditLog auditLog = new ApiAuditLog();
        auditLog.setId(UUID.randomUUID().toString());
        auditLog.setClientId(clientId);
        auditLog.setHttpMethod(httpMethod);
        auditLog.setUri(uri);
        auditLog.setQueryString(queryString);
        auditLog.setClientIp(clientIp);
        auditLog.setUserAgent(truncate(userAgent, 500));

        try {
            Object result = joinPoint.proceed();

            long duration = System.currentTimeMillis() - startTime;
            auditLog.setDurationMs(duration);
            auditLog.setStatusCode(response != null ? response.getStatus() : 200);

            saveAuditLogAsync(auditLog);

            return result;
        } catch (Exception e) {
            long duration = System.currentTimeMillis() - startTime;
            auditLog.setDurationMs(duration);
            auditLog.setStatusCode(500);
            auditLog.setErrorMessage(truncate(e.getMessage(), 1000));

            saveAuditLogAsync(auditLog);

            throw e;
        }
    }

    /**
     * 비동기 로그 저장
     */
    @Async
    @Transactional
    public void saveAuditLogAsync(ApiAuditLog auditLog) {
        try {
            apiAuditLogRepository.save(auditLog);
        } catch (Exception e) {
            log.error("Failed to save audit log", e);
        }
    }

    /**
     * 동기 로그 저장
     */
    @Transactional
    public void saveAuditLog(ApiAuditLog auditLog) {
        apiAuditLogRepository.save(auditLog);
    }

    /**
     * 로그 조회
     */
    public Page<ApiAuditLog> getLogs(Pageable pageable) {
        return apiAuditLogRepository.findAll(pageable);
    }

    /**
     * 클라이언트별 로그 조회
     */
    public Page<ApiAuditLog> getLogsByClientId(String clientId, Pageable pageable) {
        return apiAuditLogRepository.findByClientId(clientId, pageable);
    }

    /**
     * 기간별 로그 조회
     */
    public Page<ApiAuditLog> getLogsByPeriod(LocalDateTime start, LocalDateTime end, Pageable pageable) {
        return apiAuditLogRepository.findByCreatedAtBetween(start, end, pageable);
    }

    /**
     * 오래된 로그 정리 (스케줄러)
     */
    @Scheduled(cron = "0 0 2 * * *") // 매일 새벽 2시
    @Transactional
    public void cleanupOldLogs() {
        LocalDateTime cutoff = LocalDateTime.now().minusDays(retentionDays);
        int deleted = apiAuditLogRepository.deleteOldLogs(cutoff);
        log.info("Cleaned up {} old audit logs (older than {} days)", deleted, retentionDays);
    }

    private String getClientId() {
        try {
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            if (auth != null && auth.isAuthenticated() && !"anonymousUser".equals(auth.getName())) {
                return auth.getName();
            }
        } catch (Exception e) {
            // ignore
        }
        return "ANONYMOUS";
    }

    private HttpServletRequest getCurrentRequest() {
        try {
            ServletRequestAttributes attrs = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            return attrs != null ? attrs.getRequest() : null;
        } catch (Exception e) {
            return null;
        }
    }

    private HttpServletResponse getCurrentResponse() {
        try {
            ServletRequestAttributes attrs = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            return attrs != null ? attrs.getResponse() : null;
        } catch (Exception e) {
            return null;
        }
    }

    private String getClientIp(HttpServletRequest request) {
        if (request == null) return "UNKNOWN";

        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("WL-Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }

        // X-Forwarded-For에 여러 IP가 있을 경우 첫 번째 IP 사용
        if (ip != null && ip.contains(",")) {
            ip = ip.split(",")[0].trim();
        }

        return ip;
    }

    private String truncate(String value, int maxLength) {
        if (value == null) return null;
        return value.length() > maxLength ? value.substring(0, maxLength) : value;
    }
}
