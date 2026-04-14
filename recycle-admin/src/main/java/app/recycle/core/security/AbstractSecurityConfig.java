package app.recycle.core.security;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

/**
 * 보안 설정의 기본 추상 클래스
 * 프로젝트별 SecurityConfig에서 상속받아 사용
 */
public abstract class AbstractSecurityConfig {

    /**
     * 비밀번호 인코더 생성
     */
    protected PasswordEncoder createPasswordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /**
     * 인증 없이 접근 가능한 경로 반환
     * 하위 클래스에서 오버라이드하여 프로젝트별 설정
     */
    protected String[] getPermittedPaths() {
        return new String[]{
                "/login", "/logout", "/error/**",
                "/assets/**", "/webjars/**", "/favicon.ico"
        };
    }

    /**
     * CSRF 무시 경로 반환
     * 하위 클래스에서 오버라이드하여 프로젝트별 설정
     */
    protected String[] getCsrfIgnorePaths() {
        return new String[]{"/api/**"};
    }

    /**
     * 로그인 페이지 URL 반환
     */
    protected String getLoginPage() {
        return "/login";
    }

    /**
     * 로그인 성공 후 이동할 URL 반환
     */
    protected String getDefaultSuccessUrl() {
        return "/";
    }

    /**
     * 로그아웃 후 이동할 URL 반환
     */
    protected String getLogoutSuccessUrl() {
        return "/login?logout=true";
    }

    /**
     * Remember-me 토큰 유효 기간 (초)
     */
    protected int getRememberMeTokenValiditySeconds() {
        return 86400 * 7; // 7일
    }

    /**
     * 최대 동시 세션 수
     */
    protected int getMaximumSessions() {
        return 1;
    }
}
