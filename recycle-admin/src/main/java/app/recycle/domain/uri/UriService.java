package app.recycle.domain.uri;

import app.recycle.core.enums.AppType;
import app.recycle.domain.role.Role;
import app.recycle.domain.role.RoleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class UriService {

    private static final String PATH_VAR = "{{pathVar}}";
    private final UriRepository uriRepository;
    private final UriRoleRepository uriRoleRepository;
    private final RoleRepository roleRepository;

    public Optional<Uri> getUri(String id) {
        return uriRepository.findById(id);
    }

    /**
     * URI 단건 조회 (역할 정보 포함)
     */
    public Optional<Uri> getUriWithRoles(String id) {
        return uriRepository.findWithRolesById(id);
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

    public List<Uri> getFilteredUris(AppType appType, String parentId, Boolean showOnNavi, String keyword, String sortBy, String sortDir) {
        Specification<Uri> spec = Specification.where(null);

        // AppType 필터
        if (appType != null) {
            spec = spec.and((root, query, cb) -> cb.equal(root.get("appType"), appType));
        }

        // 상위코드 필터
        if (StringUtils.hasText(parentId)) {
            if ("ROOT".equals(parentId)) {
                spec = spec.and((root, query, cb) -> cb.isNull(root.get("parentId")));
            } else {
                spec = spec.and((root, query, cb) -> cb.equal(root.get("parentId"), parentId));
            }
        }

        // 메뉴 노출 필터
        if (showOnNavi != null) {
            spec = spec.and((root, query, cb) -> cb.equal(root.get("showOnNavi"), showOnNavi));
        }

        // 검색어 필터 (ID, text, uri에서 검색)
        if (StringUtils.hasText(keyword)) {
            String pattern = "%" + keyword.toLowerCase() + "%";
            spec = spec.and((root, query, cb) -> cb.or(
                    cb.like(cb.lower(root.get("id")), pattern),
                    cb.like(cb.lower(root.get("text")), pattern),
                    cb.like(cb.lower(root.get("uri")), pattern)
            ));
        }

        // 정렬
        Sort sort = Sort.by(Sort.Direction.fromString(sortDir), sortBy);
        return uriRepository.findAll(spec, sort);
    }

    /**
     * 모든 부모 ID 조회 (최적화된 쿼리 사용)
     */
    public List<String> getAllParentIds(AppType appType) {
        return uriRepository.findDistinctParentIdsByAppType(appType);
    }

    /**
     * 다음 정렬 순서 조회
     */
    public Integer getNextOrderNo(String parentId, AppType appType) {
        Integer maxOrderNo;
        if (parentId != null) {
            maxOrderNo = uriRepository.findMaxOrderNoByParentId(parentId);
        } else {
            maxOrderNo = uriRepository.findMaxOrderNoByAppTypeAndParentIdIsNull(appType);
        }
        return maxOrderNo + 1;
    }

    @Transactional
    public Uri save(Uri uri) {
        if (uri.getId() != null) {
            Optional<Uri> existingOpt = uriRepository.findById(uri.getId());
            if (existingOpt.isPresent()) {
                // 수정: 기존 엔티티를 직접 업데이트
                Uri existing = existingOpt.get();
                existing.setParentId(uri.getParentId());
                existing.setText(uri.getText());
                existing.setUri(uri.getUri());
                existing.setShowOnNavi(uri.getShowOnNavi());
                existing.setOgTitle(uri.getOgTitle());
                existing.setOgDesc(uri.getOgDesc());
                existing.setOgKeywords(uri.getOgKeywords());
                existing.setOgImage(uri.getOgImage());
                existing.setSchemaType(uri.getSchemaType());
                existing.setSchemaData(uri.getSchemaData());
                if (uri.getOrderNo() != null) {
                    existing.setOrderNo(uri.getOrderNo());
                }
                // appType은 변경하지 않음
                return uriRepository.save(existing);
            }
        }
        // 생성: 새 엔티티 저장
        uri.setIsDeleted(false);
        return uriRepository.save(uri);
    }

    @Transactional
    public void remove(String id) {
        uriRepository.softDeleteById(getCurrentUserId(), id);
    }

    @Transactional
    public void updateOrderNo(String id, Integer orderNo) {
        uriRepository.findById(id).ifPresent(uri -> {
            uri.setOrderNo(orderNo);
            uriRepository.save(uri);
        });
    }

    @Transactional
    public void updateRoles(String uriId, List<String> roleIds) {
        Uri uri = uriRepository.findById(uriId).orElse(null);
        if (uri == null || roleIds == null) {
            return;
        }

        // 기존 역할 삭제 (soft delete)
        uriRoleRepository.softDeleteByUriId(getCurrentUserId(), uriId);

        // 새 역할 추가
        for (String roleId : roleIds) {
            Role role = roleRepository.findById(roleId).orElse(null);
            if (role != null) {
                UriRole uriRole = new UriRole(
                        UUID.randomUUID().toString(),
                        uri,
                        role
                );
                uriRoleRepository.save(uriRole);
            }
        }
    }

    /**
     * 최상위 URI 트리 구조 반환
     */
    public URITopLevelVO getTopLevelUri(AppType appType) {
        List<Uri> roots = uriRepository.findByAppTypeAndParentIdIsNullOrderByOrderNoAsc(appType);
        if (roots.isEmpty()) {
            return null;
        }
        Uri topUri = roots.get(0);
        return buildUriTree(topUri);
    }

    private URITopLevelVO buildUriTree(Uri uri) {
        List<URITopLevelVO> children = new ArrayList<>();
        if (uri.getChildren() != null) {
            children = uri.getChildren().stream()
                    .sorted(Comparator.comparingInt(u -> u.getOrderNo() != null ? u.getOrderNo() : 0))
                    .map(this::buildUriTree)
                    .collect(Collectors.toList());
        }
        return new URITopLevelVO(
                uri.getId(),
                uri.getText(),
                uri.getUri(),
                uri.getShowOnNavi(),
                children
        );
    }

    /**
     * 현재 요청 URI에 매칭되는 URI 정보 반환
     */
    public URICurrentMatching getCurrentMatch(AppType appType, String requestUri) {
        String targetUri = removeLastChar(requestUri, "/");
        List<Uri> allUris = uriRepository.findAll();

        return allUris.stream()
                .filter(uri -> uri.getAppType() == appType)
                .filter(uri -> matchUri(uri.getUri(), targetUri))
                .findFirst()
                .map(uri -> new URICurrentMatching(
                        uri.getId(),
                        uri.getAppType(),
                        uri.getParentId(),
                        uri.getOrderNo(),
                        uri.getText(),
                        uri.getUri(),
                        uri.getShowOnNavi(),
                        uri.getOgTitle(),
                        uri.getOgDesc(),
                        uri.getOgKeywords(),
                        uri.getOgImage(),
                        uri.getUriRoles() != null ?
                                uri.getUriRoles().stream()
                                        .map(ur -> ur.getRole().getId())
                                        .collect(Collectors.toSet()) :
                                Collections.emptySet()
                ))
                .orElse(null);
    }

    private boolean matchUri(String patternUri, String targetUri) {
        if (patternUri == null) return false;
        String comparePath = removeLastChar(patternUri, "/");

        if (comparePath.equals(targetUri)) {
            return true;
        }

        // {{pathVar}} 패턴 매칭
        if (comparePath.contains(PATH_VAR)) {
            List<String> pathComponents = Arrays.asList(comparePath.split("/"));
            List<String> targetComponents = Arrays.asList(targetUri.split("/"));

            if (pathComponents.size() != targetComponents.size()) {
                return false;
            }

            for (int i = 0; i < pathComponents.size(); i++) {
                String pathComponent = pathComponents.get(i);
                if (pathComponent.equals(PATH_VAR)) {
                    continue;
                }
                if (!pathComponent.equals(targetComponents.get(i))) {
                    return false;
                }
            }
            return true;
        }

        return false;
    }

    /**
     * URI 계층 구조 (breadcrumb) 반환
     */
    public List<GetUriAncestry> getUriAncestry(AppType appType, String requestUri) {
        List<GetUriAncestry> hierarchy = new ArrayList<>();
        URICurrentMatching currentUri = getCurrentMatch(appType, requestUri);

        if (currentUri == null) {
            return hierarchy;
        }

        hierarchy.add(new GetUriAncestry(
                currentUri.getId(),
                currentUri.getParentId(),
                currentUri.getUri(),
                currentUri.getText()
        ));

        String parentId = currentUri.getParentId();
        while (parentId != null) {
            String finalParentId = parentId;
            Optional<Uri> parentUri = uriRepository.findById(finalParentId);
            if (parentUri.isPresent()) {
                Uri parent = parentUri.get();
                hierarchy.add(new GetUriAncestry(
                        parent.getId(),
                        parent.getParentId(),
                        parent.getUri(),
                        parent.getText()
                ));
                parentId = parent.getParentId();
            } else {
                break;
            }
        }

        Collections.reverse(hierarchy);
        return hierarchy;
    }

    private String removeLastChar(String str, String suffix) {
        if (str != null && str.length() > 1 && str.endsWith(suffix)) {
            return str.substring(0, str.length() - 1);
        }
        return str;
    }

    private String getCurrentUserId() {
        try {
            return SecurityContextHolder.getContext().getAuthentication().getName();
        } catch (Exception e) {
            return "SYSTEM";
        }
    }
}
