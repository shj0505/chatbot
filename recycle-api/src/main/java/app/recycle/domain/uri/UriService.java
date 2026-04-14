package app.recycle.domain.uri;

import app.recycle.core.enums.AppType;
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
public class UriService {

    private final UriRepository uriRepository;

    public Optional<Uri> getUri(String id) {
        return uriRepository.findById(id);
    }

    public Page<Uri> getUris(Pageable pageable) {
        return uriRepository.findAll(pageable);
    }

    public List<Uri> getRootUris(AppType appType) {
        return uriRepository.findByAppTypeAndParentIdIsNullOrderByOrderNoAsc(appType);
    }

    public List<Uri> getChildUris(String parentId) {
        return uriRepository.findByParentIdOrderByOrderNoAsc(parentId);
    }

    @Transactional
    public Uri save(Uri uri) {
        return uriRepository.save(uri);
    }

    @Transactional
    public void remove(String id) {
        uriRepository.softDeleteById(getCurrentUserId(), id);
    }

    private String getCurrentUserId() {
        try {
            return SecurityContextHolder.getContext().getAuthentication().getName();
        } catch (Exception e) {
            return "SYSTEM";
        }
    }
}
