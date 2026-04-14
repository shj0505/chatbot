package app.recycle.domain.user;

import app.recycle.domain.user.dto.UserSaveCommand;
import app.recycle.core.enums.SignUpType;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class UserService {

    private final UserRepository userRepository;
    private final BCryptPasswordEncoder passwordEncoder;

    /**
     * 사용자 단건 조회
     */
    public Optional<User> getUser(String id) {
        return userRepository.findById(id);
    }

    /**
     * 이메일로 사용자 조회
     */
    public Optional<User> getUserByEmail(String email) {
        return userRepository.findByEmail(email);
    }

    /**
     * 사용자 목록 조회 (페이징)
     */
    public Page<User> getUsers(Specification<User> spec, Pageable pageable) {
        return userRepository.findAll(spec, pageable);
    }

    /**
     * 사용자 목록 조회 (전체)
     */
    public List<User> getUsers(Specification<User> spec) {
        return userRepository.findAll(spec);
    }

    /**
     * 사용자 저장 (생성/수정)
     */
    @Transactional
    public User save(UserSaveCommand command) {
        Optional<User> existingUser = userRepository.findById(command.getId());

        String encodedPassword;
        LocalDateTime passwordUpdatedAt;
        Integer loginFailCnt;

        if (existingUser.isPresent()) {
            User user = existingUser.get();
            if (StringUtils.hasText(command.getPassword())) {
                encodedPassword = passwordEncoder.encode(command.getPassword());
                passwordUpdatedAt = LocalDateTime.now();
                loginFailCnt = user.getLoginFailCnt();
            } else {
                encodedPassword = user.getPassword();
                passwordUpdatedAt = user.getPasswordUpdatedAt();
                loginFailCnt = null;
            }
        } else {
            encodedPassword = passwordEncoder.encode(command.getPassword());
            passwordUpdatedAt = LocalDateTime.now();
            loginFailCnt = null;
        }

        User user = new User(
                command.getId(),
                encodedPassword,
                command.getEmail(),
                command.getNickname(),
                command.getSignUpType() != null ? command.getSignUpType() : SignUpType.NORMAL,
                passwordUpdatedAt,
                command.getAccountDisabled(),
                loginFailCnt,
                command.getAccountLocked()
        );

        return userRepository.save(user);
    }

    /**
     * 사용자 삭제 (소프트 삭제)
     */
    @Transactional
    public void remove(List<String> userIds) {
        userRepository.softDeleteAll(getCurrentUserId(), userIds);
    }

    /**
     * 계정 잠금 상태 변경
     */
    @Transactional
    public void updateAccountLock(String id, boolean locked) {
        userRepository.updateAccountLocked(id, locked);
    }

    /**
     * 로그인 실패 횟수 업데이트
     */
    @Transactional
    public void updateLoginFailCount(String id, Integer failCnt) {
        userRepository.updateLoginFailCnt(id, failCnt);
    }

    private String getCurrentUserId() {
        try {
            return SecurityContextHolder.getContext().getAuthentication().getName();
        } catch (Exception e) {
            return "SYSTEM";
        }
    }
}
