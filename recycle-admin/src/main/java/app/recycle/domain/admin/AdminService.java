package app.recycle.domain.admin;

import app.recycle.domain.admin.dto.AdminSaveCommand;
import app.recycle.domain.role.Role;
import app.recycle.domain.role.RoleRepository;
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
public class AdminService {

    private final AdminRepository adminRepository;
    private final AdminRoleRepository adminRoleRepository;
    private final RoleRepository roleRepository;
    private final BCryptPasswordEncoder passwordEncoder;

    /**
     * 관리자 단건 조회
     */
    public Optional<Admin> getAdmin(String id) {
        return adminRepository.findById(id);
    }

    /**
     * 관리자 단건 조회 (역할 정보 포함)
     */
    public Optional<Admin> getAdminWithRoles(String id) {
        return adminRepository.findWithRolesById(id);
    }

    /**
     * 관리자 목록 조회 (페이징)
     */
    public Page<Admin> getAdmins(Pageable pageable) {
        return adminRepository.findAll(pageable);
    }

    /**
     * 관리자 목록 조회 (조건 + 페이징)
     */
    public Page<Admin> getAdmins(Specification<Admin> spec, Pageable pageable) {
        return adminRepository.findAll(spec, pageable);
    }

    /**
     * 관리자 목록 조회 (전체)
     */
    public List<Admin> getAdmins(Specification<Admin> spec) {
        return adminRepository.findAll(spec);
    }

    /**
     * 관리자 저장 (생성/수정)
     */
    @Transactional
    public Admin save(AdminSaveCommand command) {
        // ID 결정: 수정이면 command.getId(), 생성이면 loginId 사용
        String adminId = StringUtils.hasText(command.getId()) ? command.getId() : command.getLoginId();
        Optional<Admin> existingAdminOpt = adminRepository.findById(adminId);

        Admin admin;

        if (existingAdminOpt.isPresent()) {
            // 수정: 기존 엔티티를 직접 업데이트
            admin = existingAdminOpt.get();

            // 비밀번호 변경 시에만 업데이트
            if (StringUtils.hasText(command.getPassword())) {
                admin.setPassword(passwordEncoder.encode(command.getPassword()));
                admin.setPasswordChangedAt(LocalDateTime.now().toLocalDate());
            }

            // 닉네임 업데이트
            if (StringUtils.hasText(command.getNickname())) {
                admin.setNickname(command.getNickname());
            }

            // 이메일 업데이트
            if (command.getEmail() != null) {
                admin.setEmail(command.getEmail());
            }

            // 계정 상태 업데이트
            if (command.getAccountDisabled() != null) {
                admin.setAccountDisabled(command.getAccountDisabled());
            }
            if (command.getAccountLocked() != null) {
                admin.setAccountLock(command.getAccountLocked());
            }
        } else {
            // 생성: 새 엔티티 생성
            admin = new Admin(
                    adminId,
                    passwordEncoder.encode(command.getPassword()),
                    command.getEmail(),
                    LocalDateTime.now(),
                    command.getAccountDisabled(),
                    null,
                    command.getAccountLocked()
            );
            admin.setLoginId(StringUtils.hasText(command.getLoginId()) ? command.getLoginId() : adminId);
            admin.setNickname(command.getNickname());
            admin.setIsDeleted(false);
        }

        Admin savedAdmin = adminRepository.save(admin);

        // 역할 처리
        if (command.getRoleIds() != null && !command.getRoleIds().isEmpty()) {
            // 기존 역할 소프트 삭제 (제외 역할 제외)
            List<Role> excludedRoles = roleRepository.findAllById(command.getRoleIds());
            adminRoleRepository.softDeleteAllByAdmins(
                    getCurrentUserId(),
                    List.of(savedAdmin),
                    excludedRoles
            );

            // 새 역할 추가
            for (String roleId : command.getRoleIds()) {
                Role role = roleRepository.findById(roleId).orElse(null);
                if (role != null) {
                    AdminRole adminRole = new AdminRole(
                            UUID.randomUUID().toString(),
                            savedAdmin,
                            role
                    );
                    adminRoleRepository.save(adminRole);
                }
            }
        }

        return savedAdmin;
    }

    /**
     * 관리자 삭제 (소프트 삭제)
     */
    @Transactional
    public void remove(List<String> adminIds) {
        adminRepository.softDeleteAll(getCurrentUserId(), adminIds);
    }

    /**
     * 계정 잠금 상태 변경
     */
    @Transactional
    public void updateAccountLock(String id, boolean locked) {
        adminRepository.updateAccountLocked(id, locked);
    }

    /**
     * 로그인 실패 횟수 업데이트
     */
    @Transactional
    public void updateLoginFailCount(String id, Integer failCnt) {
        adminRepository.updateLoginFailCnt(id, failCnt);
    }

    private String getCurrentUserId() {
        try {
            return SecurityContextHolder.getContext().getAuthentication().getName();
        } catch (Exception e) {
            return "SYSTEM";
        }
    }
}
