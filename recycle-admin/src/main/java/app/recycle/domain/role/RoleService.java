package app.recycle.domain.role;

import app.recycle.core.enums.AppType;
import app.recycle.domain.privilege.Privilege;
import app.recycle.domain.privilege.PrivilegeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class RoleService {

    private final RoleRepository roleRepository;
    private final RolePrivilegeRepository rolePrivilegeRepository;
    private final PrivilegeRepository privilegeRepository;

    public Optional<Role> getRole(String id) {
        return roleRepository.findById(id);
    }

    /**
     * 역할 단건 조회 (권한 정보 포함)
     */
    public Optional<Role> getRoleWithPrivileges(String id) {
        return roleRepository.findWithPrivilegesById(id);
    }

    public List<Role> getAllRoles() {
        return roleRepository.findAll();
    }

    public Page<Role> getRoles(Pageable pageable) {
        return roleRepository.findAll(pageable);
    }

    public Page<Role> getRoles(Specification<Role> spec, Pageable pageable) {
        return roleRepository.findAll(spec, pageable);
    }

    public List<Role> getRolesByAppType(AppType appType) {
        return roleRepository.findByAppTypeOrderByOrderNoAsc(appType);
    }

    public List<Role> getFilteredRoles(AppType appType, String keyword, String sortBy, String sortDir) {
        Specification<Role> spec = Specification.where(null);

        // AppType 필터
        if (appType != null) {
            spec = spec.and((root, query, cb) -> cb.equal(root.get("appType"), appType));
        }

        // 검색어 필터 (ID, description에서 검색)
        if (StringUtils.hasText(keyword)) {
            String pattern = "%" + keyword.toLowerCase() + "%";
            spec = spec.and((root, query, cb) -> cb.or(
                    cb.like(cb.lower(root.get("id")), pattern),
                    cb.like(cb.lower(root.get("description")), pattern)
            ));
        }

        // 정렬
        Sort sort = Sort.by(Sort.Direction.fromString(sortDir), sortBy);
        return roleRepository.findAll(spec, sort);
    }

    /**
     * 다음 정렬 순서 조회
     */
    public Integer getNextOrderNo(AppType appType) {
        Integer maxOrderNo = roleRepository.findMaxOrderNoByAppType(appType);
        return maxOrderNo + 1;
    }

    @Transactional
    public Role save(String id, String description, AppType appType, Integer orderNo) {
        Optional<Role> existingOpt = roleRepository.findById(id);

        Role role;
        if (existingOpt.isPresent()) {
            // 수정: 기존 엔티티를 직접 업데이트
            role = existingOpt.get();
            role.setDescription(description);
            if (orderNo != null) {
                role.setOrderNo(orderNo);
            }
            // appType은 변경하지 않음 (ADMIN/FRONT 구분 유지)
        } else {
            // 생성: 새 엔티티 생성
            role = new Role(id, description, appType, orderNo);
            role.setIsDeleted(false);
        }

        return roleRepository.save(role);
    }

    @Transactional
    public void remove(String id) {
        roleRepository.softDeleteById(getCurrentUserId(), id);
    }

    @Transactional
    public void updateOrderNo(String id, Integer orderNo) {
        roleRepository.findById(id).ifPresent(role -> {
            role.setOrderNo(orderNo);
            roleRepository.save(role);
        });
    }

    @Transactional
    public void updatePrivileges(String roleId, List<String> privilegeIds) {
        Role role = roleRepository.findById(roleId).orElse(null);
        if (role == null || privilegeIds == null) {
            return;
        }

        // 기존 권한 삭제 (soft delete)
        rolePrivilegeRepository.softDeleteByRoleId(getCurrentUserId(), roleId);

        // 새 권한 추가
        for (String privilegeId : privilegeIds) {
            Privilege privilege = privilegeRepository.findById(privilegeId).orElse(null);
            if (privilege != null) {
                RolePrivilege rolePrivilege = new RolePrivilege(
                        UUID.randomUUID().toString(),
                        role,
                        privilege
                );
                rolePrivilegeRepository.save(rolePrivilege);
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
