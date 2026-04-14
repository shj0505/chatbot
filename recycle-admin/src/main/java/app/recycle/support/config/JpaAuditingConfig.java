package app.recycle.support.config;

import app.recycle.support.security.AdminUser;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.domain.AuditorAware;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.Optional;

@Configuration
public class JpaAuditingConfig {

    @Bean
    public AuditorAware<String> auditorProvider() {
        return () -> {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

            if (authentication == null || !authentication.isAuthenticated()) {
                return Optional.of("SYSTEM");
            }

            Object principal = authentication.getPrincipal();

            if (principal instanceof AdminUser adminUser) {
                return Optional.of(adminUser.getUsername());
            }

            if (principal instanceof String username) {
                // anonymousUser 등 문자열인 경우
                if ("anonymousUser".equals(username)) {
                    return Optional.of("SYSTEM");
                }
                return Optional.of(username);
            }

            return Optional.of("SYSTEM");
        };
    }
}
