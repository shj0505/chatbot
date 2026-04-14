package app.recycle.domain.uicode;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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

    @Transactional
    public UICode save(UICode uiCode) {
        return uiCodeRepository.save(uiCode);
    }

    @Transactional
    public void remove(String id) {
        uiCodeRepository.softDeleteById(getCurrentUserId(), id);
    }

    private String getCurrentUserId() {
        try {
            return SecurityContextHolder.getContext().getAuthentication().getName();
        } catch (Exception e) {
            return "SYSTEM";
        }
    }
}
