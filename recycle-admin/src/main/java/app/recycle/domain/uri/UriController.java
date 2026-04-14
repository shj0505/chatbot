package app.recycle.domain.uri;

import app.recycle.core.enums.AppType;
import app.recycle.core.exception.BusinessException;
import app.recycle.core.exception.ErrorCode;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@RestController
@RequiredArgsConstructor
@Tag(name = "Uri", description = "URI/메뉴 관리 API")
public class UriController {

    private final UriService uriService;

    @GetMapping("/api/uri/{appType}/list")
    @Operation(summary = "URI 목록 조회 (테이블용)", description = "앱 타입별 URI 목록을 플랫 리스트로 조회합니다")
    public ResponseEntity<Map<String, Object>> getList(
            @PathVariable AppType appType,
            @RequestParam(required = false) String parentId,
            @RequestParam(required = false) Boolean showOnNavi,
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "orderNo") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDir) {

        List<Uri> uris = uriService.getFilteredUris(appType, parentId, showOnNavi, keyword, sortBy, sortDir);
        List<String> parentIds = uriService.getAllParentIds(appType);

        Map<String, Object> response = new HashMap<>();
        response.put("content", uris.stream().map(UriResponse::simpleFrom).collect(Collectors.toList()));
        response.put("parentIds", parentIds);
        response.put("totalElements", uris.size());
        return ResponseEntity.ok(response);
    }

    @GetMapping("/api/uri/topTier/{appType}")
    @Operation(summary = "URI 트리 조회", description = "앱 타입별 URI 트리 구조를 조회합니다")
    public ResponseEntity<Map<String, Object>> getTopTier(@PathVariable AppType appType) {
        List<Uri> rootUris = uriService.getRootUris(appType);
        Map<String, Object> tree = buildTreeResponse(appType.name(), rootUris);
        return ResponseEntity.ok(tree);
    }

    private Map<String, Object> buildTreeResponse(String rootText, List<Uri> uris) {
        Map<String, Object> root = new HashMap<>();
        root.put("text", rootText);

        List<Map<String, Object>> nodes = uris.stream()
                .sorted(Comparator.comparing(u -> u.getOrderNo() != null ? u.getOrderNo() : Integer.MAX_VALUE))
                .map(this::convertToTreeNode)
                .collect(Collectors.toList());

        root.put("nodes", nodes);
        return root;
    }

    private Map<String, Object> convertToTreeNode(Uri uri) {
        Map<String, Object> node = new HashMap<>();
        node.put("id", uri.getId());
        node.put("text", uri.getText() + (uri.getUri() != null ? " (" + uri.getUri() + ")" : ""));
        node.put("orderNo", uri.getOrderNo());

        List<Uri> children = uriService.getChildUris(uri.getId());
        if (!children.isEmpty()) {
            List<Map<String, Object>> childNodes = children.stream()
                    .sorted(Comparator.comparing(u -> u.getOrderNo() != null ? u.getOrderNo() : Integer.MAX_VALUE))
                    .map(this::convertToTreeNode)
                    .collect(Collectors.toList());
            node.put("nodes", childNodes);
        }

        return node;
    }

    @GetMapping("/api/uri/{appType}/{id}")
    @Operation(summary = "URI 상세 조회", description = "URI ID로 상세 정보를 조회합니다")
    public ResponseEntity<Map<String, Object>> get(@PathVariable AppType appType, @PathVariable String id) {
        Uri uri = uriService.getUriWithRoles(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.URI_NOT_FOUND));

        Map<String, Object> response = new HashMap<>();
        response.put("item", UriResponse.from(uri));
        return ResponseEntity.ok(response);
    }

    @PostMapping("/api/uri/save")
    @Operation(summary = "URI 저장", description = "URI를 생성하거나 수정합니다")
    public ResponseEntity<Map<String, Object>> save(@Valid UriRequest request) {
        // parentId가 빈 문자열이나 "undefined"인 경우 null로 처리
        String parentId = request.getParentId();
        if (parentId != null && (parentId.isEmpty() || "undefined".equals(parentId))) {
            parentId = null;
        }

        Uri uri = new Uri(
                request.getId() != null && !request.getId().isEmpty() ? request.getId() : UUID.randomUUID().toString(),
                request.getAppType(),
                parentId,
                request.getOrderNo() != null ? request.getOrderNo() : uriService.getNextOrderNo(parentId, request.getAppType()),
                request.getText(),
                request.getUri(),
                request.getShowOnNavi(),
                request.getOgTitle(),
                request.getOgDesc(),
                request.getOgKeywords(),
                request.getOgImage(),
                request.getSchemaType(),
                request.getSchemaData()
        );

        Uri saved = uriService.save(uri);

        // Update roles
        if (request.getRoles() != null) {
            uriService.updateRoles(saved.getId(), request.getRoles());
        }

        Map<String, Object> response = new HashMap<>();
        response.put("message", "저장되었습니다.");
        response.put("item", saved.getId());
        return ResponseEntity.ok(response);
    }

    @PostMapping("/api/uri/remove")
    @Operation(summary = "URI 삭제", description = "URI를 삭제합니다")
    public ResponseEntity<Map<String, Object>> remove(@RequestParam String id, @RequestParam(required = false) String parentId) {
        uriService.remove(id);
        Map<String, Object> response = new HashMap<>();
        response.put("message", "삭제되었습니다.");
        return ResponseEntity.ok(response);
    }

    @PostMapping("/api/uri/switchOrderNo")
    @Operation(summary = "URI 순서 변경", description = "URI의 정렬 순서를 변경합니다")
    public ResponseEntity<Void> switchOrderNo(@RequestBody List<Map<String, Object>> updateList) {
        for (Map<String, Object> item : updateList) {
            String id = (String) item.get("id");
            Integer orderNo = (Integer) item.get("orderNo");
            uriService.updateOrderNo(id, orderNo);
        }
        return ResponseEntity.ok().build();
    }
}
