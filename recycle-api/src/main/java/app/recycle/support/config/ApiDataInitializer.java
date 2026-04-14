package app.recycle.support.config;

import app.recycle.core.entity.ApiClient;
import app.recycle.core.repository.ApiClientRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

/**
 * API 인증 관련 초기 데이터 생성
 * - ApiClient (API 클라이언트)
 * - 기존 테이블과 연관 없음
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class ApiDataInitializer implements ApplicationRunner {

    private final ApiClientRepository apiClientRepository;
    private final BCryptPasswordEncoder passwordEncoder;

    @Value("${app.initData.api:false}")
    private boolean isApiDataRequired;

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (!isApiDataRequired) {
            log.info("API data initialization skipped (app.initData.api=false)");
            return;
        }

        log.info("Initializing API authentication data...");

        // API 클라이언트 생성
        initApiClients();

        log.info("API authentication data initialization completed.");
    }

    private void initApiClients() {
        // 기본 테스트용 API 클라이언트
        createApiClientIfNotExists(
                "test-client",
                "test-secret-key",
                "테스트 클라이언트",
                "개발/테스트용 API 클라이언트",
                "ROLE_API_USER"
        );

        // 관리자용 API 클라이언트
        createApiClientIfNotExists(
                "admin-client",
                "admin-secret-key",
                "관리자 클라이언트",
                "관리자 시스템용 API 클라이언트",
                "ROLE_API_ADMIN,ROLE_API_USER"
        );

        // 모바일 앱용 API 클라이언트
        createApiClientIfNotExists(
                "mobile-app",
                "mobile-secret-key",
                "모바일 앱",
                "모바일 애플리케이션용 API 클라이언트",
                "ROLE_API_USER"
        );
    }

    private void createApiClientIfNotExists(String clientId, String clientSecret, String name, String description, String roles) {
        if (apiClientRepository.findByClientId(clientId).isEmpty()) {
            ApiClient client = new ApiClient();
            client.setId(UUID.randomUUID().toString());
            client.setClientId(clientId);
            client.setClientSecret(passwordEncoder.encode(clientSecret));
            client.setName(name);
            client.setDescription(description);
            client.setRoles(roles);
            client.setStatus("ACTIVE");
            client.setDailyRateLimit(10000);    // 일일 10,000회
            client.setMinuteRateLimit(100);     // 분당 100회

            apiClientRepository.save(client);
            log.info("Created API client: {} / {}", clientId, clientSecret);
        }
    }
}
