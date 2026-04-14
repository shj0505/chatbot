package app.recycle.domain.uicode;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class UICodeService {

    private final UICodeRepository uiCodeRepository;

    public List<UICode> getChildCodes(String parentId) {
        return uiCodeRepository.findByParentIdOrderByOrderNoAsc(parentId);
    }
}
