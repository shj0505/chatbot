package app.recycle.support.security;

import app.recycle.domain.user.User;
import app.recycle.domain.user.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class FrontDetailsService implements UserDetailsService {

    private static final int MAX_LOGIN_FAIL_COUNT = 5;

    private final UserRepository userRepository;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        User user = userRepository.findById(username)
                .orElseThrow(() -> new UsernameNotFoundException("사용자를 찾을 수 없습니다: " + username));

        // 계정 잠금 확인
        boolean isAccountLocked = Boolean.TRUE.equals(user.getAccountLocked());
        if (isAccountLocked) {
            log.warn("계정 잠금 상태 - 사용자: {}", username);
        }

        // 계정 비활성화 확인
        boolean isAccountEnabled = !Boolean.TRUE.equals(user.getAccountDisabled());

        List<SimpleGrantedAuthority> authorities = user.getUserRoles().stream()
                .map(userRole -> new SimpleGrantedAuthority("ROLE_" + userRole.getRole().getId()))
                .collect(Collectors.toList());

        return new FrontUser(
                user.getId(),
                user.getId(), // username = id
                user.getPassword(),
                user.getNickname(),
                user.getEmail(),
                isAccountEnabled,           // enabled
                true,                        // accountNonExpired
                true,                        // credentialsNonExpired
                !isAccountLocked,            // accountNonLocked
                authorities
        );
    }

    /**
     * 로그인 실패 시 실패 횟수 증가 및 계정 잠금 처리
     */
    @Transactional
    public void incrementLoginFailCount(String username) {
        userRepository.findById(username).ifPresent(user -> {
            int failCnt = (user.getLoginFailCnt() != null ? user.getLoginFailCnt() : 0) + 1;
            user.setLoginFailCnt(failCnt);

            if (failCnt >= MAX_LOGIN_FAIL_COUNT) {
                user.setAccountLocked(true);
                log.warn("계정 잠금 - 사용자: {}, 로그인 실패 횟수: {}", username, failCnt);
            } else {
                log.info("로그인 실패 - 사용자: {}, 실패 횟수: {}/{}", username, failCnt, MAX_LOGIN_FAIL_COUNT);
            }

            userRepository.save(user);
        });
    }

    /**
     * 로그인 성공 시 실패 횟수 초기화
     */
    @Transactional
    public void resetLoginFailCount(String username) {
        userRepository.findById(username).ifPresent(user -> {
            if (user.getLoginFailCnt() != null && user.getLoginFailCnt() > 0) {
                user.setLoginFailCnt(0);
                userRepository.save(user);
                log.info("로그인 성공 - 사용자: {}, 실패 횟수 초기화", username);
            }
        });
    }

    /**
     * 계정 잠금 여부 확인
     */
    public boolean isAccountLocked(String username) {
        return userRepository.findById(username)
                .map(user -> Boolean.TRUE.equals(user.getAccountLocked()))
                .orElse(false);
    }
}
