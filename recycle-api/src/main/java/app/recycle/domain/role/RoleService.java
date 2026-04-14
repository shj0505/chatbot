package app.recycle.domain.role;

import app.recycle.core.enums.AppType;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class RoleService {

    private final RoleRepository roleRepository;

    public Optional<Role> getRole(String id) {
        return roleRepository.findById(id);
    }

    public Page<Role> getRoles(Specification<Role> spec, Pageable pageable) {
        return roleRepository.findAll(spec, pageable);
    }

    public List<Role> getRolesByAppType(AppType appType) {
        return roleRepository.findByAppTypeOrderByOrderNoAsc(appType);
    }

    @Transactional
    public Role save(String id, String description, AppType appType, Integer orderNo) {
        Role role = new Role(id, description, appType, orderNo);
        return roleRepository.save(role);
    }

    @Transactional
    public void remove(String id) {
        roleRepository.softDeleteById(getCurrentUserId(), id);
    }

    private String getCurrentUserId() {
        try {
            return SecurityContextHolder.getContext().getAuthentication().getName();
        } catch (Exception e) {
            return "SYSTEM";
        }
    }
}
