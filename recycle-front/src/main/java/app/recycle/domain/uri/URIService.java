package app.recycle.domain.uri;

import app.recycle.core.enums.AppType;
import app.recycle.domain.uri.model.GetTopLevelUri;
import app.recycle.domain.uri.model.GetUriAncestry;
import app.recycle.domain.uri.model.URICurrentMatching;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class URIService {

    public static final String PATH_VAR = "{{pathVar}}";

    private final URIRepository uriRepository;

    /**
     * 앱 타입별 모든 URI 조회 (캐싱)
     */
    @Cacheable("URIItemsByAppTypeCache")
    @Transactional(readOnly = true)
    public List<URI> getUrisByAppType(AppType appType) {
        return uriRepository.findAllByAppType(appType);
    }

    /**
     * 현재 요청 URI에 매칭되는 URI 정보 조회
     */
    public URICurrentMatching getCurrentMatch(AppType appType, String requestUri) {
        String targetUri = removeLastChar(requestUri, "/");

        return getUrisByAppType(appType).stream()
                .filter(uri -> {
                    String comparePath = removeLastChar(uri.getUri(), "/");
                    if (comparePath.equals(targetUri)) {
                        return true;
                    }

                    // {{pathVar}} 패턴 매칭
                    if (comparePath.endsWith("/" + PATH_VAR)) {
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
                })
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
                        Collections.emptySet()))
                .orElse(null);
    }

    /**
     * 최상위 계층 URI 조회 (네비게이션용)
     */
    @Cacheable("URITopTierCache")
    @Transactional(readOnly = true)
    public GetTopLevelUri getTopLevelUri(AppType appType) {
        URI topTier = uriRepository.findByAppTypeAndParentIdIsNull(appType)
                .orElseThrow(() -> new RuntimeException("최상위 URI가 없습니다: " + appType));

        return recursiveMapping(topTier);
    }

    /**
     * 현재 URI의 상위 계층 목록 조회 (브레드크럼용)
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
                currentUri.getText()));

        String parentId = currentUri.getParentId();
        while (parentId != null) {
            final String searchParentId = parentId;
            Optional<URI> parentUri = getUrisByAppType(appType).stream()
                    .filter(uri -> uri.getId().equals(searchParentId))
                    .findFirst();

            if (parentUri.isPresent()) {
                URI parent = parentUri.get();
                hierarchy.add(new GetUriAncestry(
                        parent.getId(),
                        parent.getParentId(),
                        parent.getUri(),
                        parent.getText()));
                parentId = parent.getParentId();
            } else {
                break;
            }
        }

        Collections.reverse(hierarchy);
        return hierarchy;
    }

    /**
     * URI 저장
     */
    @Transactional
    public URI save(URI uri) {
        return uriRepository.save(uri);
    }

    /**
     * 앱 타입별 모든 URI 삭제
     */
    @Transactional
    public void deleteAllByAppType(AppType appType) {
        uriRepository.deleteAllByAppType(appType);
    }

    private GetTopLevelUri recursiveMapping(URI uri) {
        List<GetTopLevelUri> children = uri.getChildren() != null
                ? uri.getChildren().stream()
                        .map(this::recursiveMapping)
                        .collect(Collectors.toList())
                : Collections.emptyList();

        return new GetTopLevelUri(
                uri.getId(),
                uri.getAppType(),
                uri.getText(),
                uri.getUri(),
                uri.getShowOnNavi(),
                uri.getOrderNo(),
                children);
    }

    private String removeLastChar(String str, String lastChar) {
        if (str == null) return "";
        return str.endsWith(lastChar) ? str.substring(0, str.length() - lastChar.length()) : str;
    }
}
