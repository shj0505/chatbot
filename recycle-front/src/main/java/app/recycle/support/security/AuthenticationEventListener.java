package app.recycle.support.security;

import app.recycle.domain.user.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.security.authentication.event.AuthenticationFailureBadCredentialsEvent;
import org.springframework.security.authentication.event.AuthenticationSuccessEvent;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * 로그인 인증 이벤트 리스너
 * - 로그인 실패 시 실패 횟수 증가 및 계정 잠금
 * - 로그인 성공 시 실패 횟수 초기화
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class AuthenticationEventListener {

    private static final int MAX_LOGIN_FAIL_COUNT = 5;

    private final UserRepository userRepository;

    /**
     * 로그인 성공 이벤트 처리
     * - 실패 횟수 초기화
     */
    @EventListener
    @Transactional
    public void onAuthenticationSuccess(AuthenticationSuccessEvent event) {
        String username = event.getAuthentication().getName();

        userRepository.findById(username).ifPresent(user -> {
            if (user.getLoginFailCnt() != null && user.getLoginFailCnt() > 0) {
                userRepository.updateLoginFailCnt(username, 0);
                log.info("로그인 성공 - 실패 횟수 초기화: {}", username);
            }
        });
    }

    /**
     * 로그인 실패 이벤트 처리
     * - 실패 횟수 증가
     * - 5회 이상 실패 시 계정 잠금
     */
    @EventListener
    @Transactional
    public void onAuthenticationFailure(AuthenticationFailureBadCredentialsEvent event) {
        String username = (String) event.getAuthentication().getPrincipal();

        userRepository.findById(username).ifPresent(user -> {
            int failCount = (user.getLoginFailCnt() != null ? user.getLoginFailCnt() : 0) + 1;
            userRepository.updateLoginFailCnt(username, failCount);

            log.warn("로그인 실패 - 사용자: {}, 실패 횟수: {}", username, failCount);

            // 5회 이상 실패 시 계정 잠금
            if (failCount >= MAX_LOGIN_FAIL_COUNT && !Boolean.TRUE.equals(user.getAccountLocked())) {
                userRepository.updateAccountLocked(username, true);
                log.warn("계정 잠금 - 사용자: {} (로그인 {}회 실패)", username, failCount);
            }
        });
    }
}
