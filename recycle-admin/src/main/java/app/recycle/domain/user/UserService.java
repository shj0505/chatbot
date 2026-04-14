package app.recycle.domain.user;

import app.recycle.domain.role.Role;
import app.recycle.domain.role.RoleRepository;
import app.recycle.domain.user.dto.UserSaveCommand;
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
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class UserService {

    private final UserRepository userRepository;
    private final UserRoleRepository userRoleRepository;
    private final RoleRepository roleRepository;
    private final BCryptPasswordEncoder passwordEncoder;

    /**
     * 사용자 단건 조회
     */
    public Optional<User> getUser(String id) {
        Optional<User> user = userRepository.findById(id);
        // Lazy 로딩된 userRoles 초기화
        user.ifPresent(u -> {
            if (u.getUserRoles() != null) {
                u.getUserRoles().size(); // 강제 초기화
                u.getUserRoles().forEach(ur -> {
                    if (ur.getRole() != null) {
                        ur.getRole().getId(); // 강제 초기화
                    }
                });
            }
        });
        return user;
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
    public Page<User> getUsers(Pageable pageable) {
        return userRepository.findAll(pageable);
    }

    /**
     * 사용자 목록 조회 (조건 + 페이징)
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
        Optional<User> existingUserOpt = userRepository.findById(command.getId());

        User user;

        if (existingUserOpt.isPresent()) {
            // 수정: 기존 엔티티를 직접 업데이트
            user = existingUserOpt.get();

            // 비밀번호 변경 시에만 업데이트
            if (StringUtils.hasText(command.getPassword())) {
                user.setPassword(passwordEncoder.encode(command.getPassword()));
                user.setPasswordUpdatedAt(LocalDateTime.now());
            }

            // 이메일 업데이트
            if (command.getEmail() != null) {
                user.setEmail(command.getEmail());
            }

            // 닉네임 업데이트
            if (command.getNickname() != null) {
                user.setNickname(command.getNickname());
            }

            // 계정 상태 업데이트
            if (command.getAccountDisabled() != null) {
                user.setAccountDisabled(command.getAccountDisabled());
            }
            if (command.getAccountLocked() != null) {
                user.setAccountLocked(command.getAccountLocked());
            }
        } else {
            // 생성: 새 엔티티 생성
            user = new User(
                    command.getId(),
                    passwordEncoder.encode(command.getPassword()),
                    command.getEmail(),
                    command.getNickname(),
                    command.getSignUpType() != null ? command.getSignUpType() : SignUpType.NORMAL,
                    LocalDateTime.now(),
                    command.getAccountDisabled(),
                    null,
                    command.getAccountLocked()
            );
            user.setIsDeleted(false);
        }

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

    /**
     * 사용자 기본 정보 업데이트
     */
    @Transactional
    public User update(User user) {
        return userRepository.save(user);
    }

    /**
     * 사용자 역할 업데이트
     */
    @Transactional
    public void updateRoles(String userId, List<String> roleIds) {
        User user = userRepository.findById(userId).orElse(null);
        if (user == null || roleIds == null) {
            return;
        }

        // 기존 역할 삭제 (soft delete)
        userRoleRepository.softDeleteByUserId(getCurrentUserId(), userId);

        // 새 역할 추가
        for (String roleId : roleIds) {
            Role role = roleRepository.findById(roleId).orElse(null);
            if (role != null) {
                UserRole userRole = new UserRole(
                        UUID.randomUUID().toString(),
                        user,
                        role
                );
                userRoleRepository.save(userRole);
            }
        }
    }

    private String getCurrentUserId() {
        try {
            return SecurityContextHolder.getContext().getAuthentication().getName();
        } catch (Exception e) {
            return "SYSTEM";
        }
    }
}
