package app.recycle.domain.privilege;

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
public class PrivilegeService {

    private final PrivilegeRepository privilegeRepository;

    public Optional<Privilege> getPrivilege(String id) {
        return privilegeRepository.findById(id);
    }

    public Page<Privilege> getPrivileges(Specification<Privilege> spec, Pageable pageable) {
        return privilegeRepository.findAll(spec, pageable);
    }

    public List<Privilege> getPrivilegesByAppType(AppType appType) {
        return privilegeRepository.findByAppTypeOrderByOrderNoAsc(appType);
    }

    @Transactional
    public Privilege save(String id, String description, AppType appType, Integer orderNo) {
        Privilege privilege = new Privilege(id, description, appType, orderNo);
        return privilegeRepository.save(privilege);
    }

    @Transactional
    public void remove(String id) {
        privilegeRepository.softDeleteById(getCurrentUserId(), id);
    }

    private String getCurrentUserId() {
        try {
            return SecurityContextHolder.getContext().getAuthentication().getName();
        } catch (Exception e) {
            return "SYSTEM";
        }
    }
}
