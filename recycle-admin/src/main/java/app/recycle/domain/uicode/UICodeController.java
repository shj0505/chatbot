package app.recycle.domain.uicode;

import app.recycle.core.exception.BusinessException;
import app.recycle.core.exception.ErrorCode;
import app.recycle.domain.uicode.dto.UICodeRequest;
import app.recycle.domain.uicode.dto.UICodeResponse;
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
@Tag(name = "UICode", description = "UI 코드 관리 API")
public class UICodeController {

    private final UICodeService uiCodeService;

    @GetMapping("/api/uicode/list")
    @Operation(summary = "UI 코드 목록 조회", description = "UI 코드를 플랫 리스트로 조회합니다 (필터링/검색 지원)")
    public ResponseEntity<Map<String, Object>> getList(
            @RequestParam(required = false) String parentId,
            @RequestParam(required = false) Boolean inUse,
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "orderNo") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDir) {

        List<UICode> codes = uiCodeService.getFilteredCodes(parentId, inUse, keyword, sortBy, sortDir);
        List<String> parentIds = uiCodeService.getAllParentIds();

        Map<String, Object> response = new HashMap<>();
        response.put("content", codes.stream().map(UICodeResponse::from).collect(Collectors.toList()));
        response.put("parentIds", parentIds);
        response.put("totalElements", codes.size());
        return ResponseEntity.ok(response);
    }

    @GetMapping("/api/uicode/topTier")
    @Operation(summary = "UI 코드 트리 조회", description = "UI 코드를 트리 구조로 조회합니다")
    public ResponseEntity<Map<String, Object>> getTopTier() {
        List<UICode> rootCodes = uiCodeService.getRootCodes();
        Map<String, Object> tree = buildTreeResponse("UI 코드", rootCodes);
        return ResponseEntity.ok(tree);
    }

    private Map<String, Object> buildTreeResponse(String rootText, List<UICode> codes) {
        Map<String, Object> root = new HashMap<>();
        root.put("id", "root");
        root.put("codeText", rootText);
        root.put("codeValue", "");

        List<Map<String, Object>> nodes = codes.stream()
                .sorted(Comparator.comparing(c -> c.getOrderNo() != null ? c.getOrderNo() : Integer.MAX_VALUE))
                .map(this::convertToTreeNode)
                .collect(Collectors.toList());

        root.put("nodes", nodes);
        return root;
    }

    private Map<String, Object> convertToTreeNode(UICode code) {
        Map<String, Object> node = new HashMap<>();
        node.put("id", code.getId());
        node.put("codeText", code.getCodeText());
        node.put("codeValue", code.getCodeValue());
        node.put("orderNo", code.getOrderNo());

        List<UICode> children = uiCodeService.getChildCodes(code.getId());
        if (!children.isEmpty()) {
            List<Map<String, Object>> childNodes = children.stream()
                    .sorted(Comparator.comparing(c -> c.getOrderNo() != null ? c.getOrderNo() : Integer.MAX_VALUE))
                    .map(this::convertToTreeNode)
                    .collect(Collectors.toList());
            node.put("nodes", childNodes);
        }

        return node;
    }

    @GetMapping("/api/uicode/{id}")
    @Operation(summary = "UI 코드 조회", description = "UI 코드 ID로 단건 조회합니다")
    public ResponseEntity<UICodeResponse> get(@PathVariable String id) {
        UICode uiCode = uiCodeService.getUICode(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.UICODE_NOT_FOUND));
        return ResponseEntity.ok(UICodeResponse.from(uiCode));
    }

    @PostMapping("/api/uicode/save")
    @Operation(summary = "UI 코드 저장", description = "UI 코드를 생성하거나 수정합니다")
    public ResponseEntity<Map<String, Object>> save(@RequestBody @Valid UICodeRequest request) {
        UICode uiCode = new UICode(
                request.getId(),
                request.getParentId(),
                request.getOrderNo() != null ? request.getOrderNo() : uiCodeService.getNextOrderNo(request.getParentId()),
                request.getCodeText(),
                request.getCodeValue(),
                request.getMsgCode(),
                request.getInUse(),
                null
        );
        UICode saved = uiCodeService.save(uiCode);

        Map<String, Object> response = new HashMap<>();
        response.put("id", saved.getId());
        return ResponseEntity.ok(response);
    }

    @PostMapping("/api/uicode/remove")
    @Operation(summary = "UI 코드 삭제", description = "UI 코드를 삭제합니다")
    public ResponseEntity<Map<String, Object>> remove(@RequestParam String id) {
        uiCodeService.remove(id);
        Map<String, Object> response = new HashMap<>();
        response.put("message", "삭제되었습니다.");
        return ResponseEntity.ok(response);
    }

    @PostMapping({"/api/uicode/switchOrderNo", "/api/uicode/sort"})
    @Operation(summary = "UI 코드 순서 변경", description = "UI 코드의 정렬 순서를 변경합니다")
    public ResponseEntity<Void> switchOrderNo(@RequestBody List<Map<String, Object>> updateList) {
        for (Map<String, Object> item : updateList) {
            String id = (String) item.get("id");
            Integer orderNo = (Integer) item.get("orderNo");
            uiCodeService.updateOrderNo(id, orderNo);
        }
        return ResponseEntity.ok().build();
    }
}
