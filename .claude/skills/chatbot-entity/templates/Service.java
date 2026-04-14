package app.recycle.domain.{{featureName}};

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * {{EntityName}} Service
 * 기본 원칙:
 *   - 클래스 레벨 @Transactional(readOnly = true)
 *   - 쓰기 메서드는 개별 @Transactional 명시
 *   - 비즈니스 로직은 엔티티 메서드 또는 Service에서 처리
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class {{EntityName}}Service {

    private final {{EntityName}}Repository {{entityName}}Repository;

    // ── 조회 ──────────────────────────────────────────────

    public Optional<{{EntityName}}> get{{EntityName}}(Long id) {
        return {{entityName}}Repository.findById(id);
    }

    public Page<{{EntityName}}> get{{EntityName}}s(Pageable pageable) {
        return {{entityName}}Repository.findAll(pageable);
    }

    public Page<{{EntityName}}> get{{EntityName}}s(Specification<{{EntityName}}> spec, Pageable pageable) {
        return {{entityName}}Repository.findAll(spec, pageable);
    }

    public List<{{EntityName}}> get{{EntityName}}s(Specification<{{EntityName}}> spec) {
        return {{entityName}}Repository.findAll(spec);
    }

    // ── 저장 ──────────────────────────────────────────────

    @Transactional
    public {{EntityName}} save({{EntityName}} entity) {
        return {{entityName}}Repository.save(entity);
    }

    // ── 삭제 (소프트) ─────────────────────────────────────

    @Transactional
    public void remove(List<Long> ids) {
        {{entityName}}Repository.softDeleteAllByIds(getCurrentUserId(), ids);
    }

    // ── 내부 유틸 ─────────────────────────────────────────

    private String getCurrentUserId() {
        try {
            return SecurityContextHolder.getContext().getAuthentication().getName();
        } catch (Exception e) {
            return "SYSTEM";
        }
    }
}
