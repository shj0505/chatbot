package app.recycle.domain.uicode;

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

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class UICodeService {

    private final UICodeRepository uiCodeRepository;

    public Optional<UICode> getUICode(String id) {
        return uiCodeRepository.findById(id);
    }

    public Page<UICode> getUICodes(Pageable pageable) {
        return uiCodeRepository.findAll(pageable);
    }

    public List<UICode> getRootCodes() {
        return uiCodeRepository.findByParentIdIsNullOrderByOrderNoAsc();
    }

    public List<UICode> getChildCodes(String parentId) {
        return uiCodeRepository.findByParentIdOrderByOrderNoAsc(parentId);
    }

    public List<UICode> getFilteredCodes(String parentId, Boolean inUse, String keyword, String sortBy, String sortDir) {
        Specification<UICode> spec = Specification.where(null);

        // 상위코드 필터
        if (StringUtils.hasText(parentId)) {
            if ("ROOT".equals(parentId)) {
                spec = spec.and((root, query, cb) -> cb.isNull(root.get("parentId")));
            } else {
                spec = spec.and((root, query, cb) -> cb.equal(root.get("parentId"), parentId));
            }
        }

        // 사용여부 필터
        if (inUse != null) {
            spec = spec.and((root, query, cb) -> cb.equal(root.get("inUse"), inUse));
        }

        // 검색어 필터 (ID, codeText, codeValue에서 검색)
        if (StringUtils.hasText(keyword)) {
            String pattern = "%" + keyword.toLowerCase() + "%";
            spec = spec.and((root, query, cb) -> cb.or(
                    cb.like(cb.lower(root.get("id")), pattern),
                    cb.like(cb.lower(root.get("codeText")), pattern),
                    cb.like(cb.lower(root.get("codeValue")), pattern)
            ));
        }

        // 정렬
        Sort sort = Sort.by(Sort.Direction.fromString(sortDir), sortBy);
        return uiCodeRepository.findAll(spec, sort);
    }

    /**
     * 모든 부모 ID 조회 (최적화된 쿼리 사용)
     */
    public List<String> getAllParentIds() {
        return uiCodeRepository.findDistinctParentIds();
    }

    /**
     * 다음 정렬 순서 조회
     */
    public Integer getNextOrderNo(String parentId) {
        Integer maxOrderNo;
        if (parentId != null) {
            maxOrderNo = uiCodeRepository.findMaxOrderNoByParentId(parentId);
        } else {
            maxOrderNo = uiCodeRepository.findMaxOrderNoByParentIdIsNull();
        }
        return maxOrderNo + 1;
    }

    @Transactional
    public UICode save(UICode uiCode) {
        if (uiCode.getId() != null) {
            Optional<UICode> existingOpt = uiCodeRepository.findById(uiCode.getId());
            if (existingOpt.isPresent()) {
                // 수정: 기존 엔티티를 직접 업데이트
                UICode existing = existingOpt.get();
                existing.setParentId(uiCode.getParentId());
                existing.setCodeText(uiCode.getCodeText());
                existing.setCodeValue(uiCode.getCodeValue());
                existing.setMsgCode(uiCode.getMsgCode());
                existing.setInUse(uiCode.getInUse());
                if (uiCode.getOrderNo() != null) {
                    existing.setOrderNo(uiCode.getOrderNo());
                }
                return uiCodeRepository.save(existing);
            }
        }
        // 생성: 새 엔티티 저장
        uiCode.setIsDeleted(false);
        return uiCodeRepository.save(uiCode);
    }

    @Transactional
    public void remove(String id) {
        uiCodeRepository.softDeleteById(getCurrentUserId(), id);
    }

    @Transactional
    public void updateOrderNo(String id, Integer orderNo) {
        uiCodeRepository.findById(id).ifPresent(code -> {
            code.setOrderNo(orderNo);
            uiCodeRepository.save(code);
        });
    }

    private String getCurrentUserId() {
        try {
            return SecurityContextHolder.getContext().getAuthentication().getName();
        } catch (Exception e) {
            return "SYSTEM";
        }
    }
}
