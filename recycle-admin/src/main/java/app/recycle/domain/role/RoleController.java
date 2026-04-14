package app.recycle.domain.role;

import app.recycle.core.enums.AppType;
import app.recycle.core.exception.BusinessException;
import app.recycle.core.exception.ErrorCode;
import app.recycle.domain.role.dto.RoleRequest;
import app.recycle.domain.role.dto.RoleResponse;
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
@Tag(name = "Role", description = "역할 관리 API")
public class RoleController {

    private final RoleService roleService;

    @GetMapping("/api/adminRole/list")
    @Operation(summary = "관리자 역할 목록 조회", description = "관리자 역할을 플랫 리스트로 조회합니다")
    public ResponseEntity<Map<String, Object>> getAdminRoleList(
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "orderNo") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDir) {

        List<Role> roles = roleService.getFilteredRoles(AppType.ADMIN, keyword, sortBy, sortDir);

        Map<String, Object> response = new HashMap<>();
        response.put("content", roles.stream().map(RoleResponse::simpleFrom).collect(Collectors.toList()));
        response.put("totalElements", roles.size());
        return ResponseEntity.ok(response);
    }

    @GetMapping("/api/adminRole/get/recursiveItems")
    @Operation(summary = "역할 트리 조회", description = "역할 목록을 트리 구조로 조회합니다")
    public ResponseEntity<Map<String, Object>> getRecursiveItems() {
        List<Role> roles = roleService.getAllRoles();

        List<RoleResponse> items = roles.stream()
                .sorted(Comparator.comparing(r -> r.getOrderNo() != null ? r.getOrderNo() : Integer.MAX_VALUE))
                .map(RoleResponse::simpleFrom)
                .collect(Collectors.toList());

        Map<String, Object> response = new HashMap<>();
        response.put("items", items);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/api/adminRole/get/{id}")
    @Operation(summary = "역할 상세 조회", description = "역할 ID로 상세 정보를 조회합니다")
    public ResponseEntity<Map<String, Object>> get(@PathVariable String id) {
        Role role = roleService.getRoleWithPrivileges(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.ROLE_NOT_FOUND));

        Map<String, Object> response = new HashMap<>();
        response.put("item", RoleResponse.from(role));
        return ResponseEntity.ok(response);
    }

    @PostMapping("/api/adminRole/save")
    @Operation(summary = "역할 생성", description = "새로운 역할을 생성합니다")
    public ResponseEntity<Map<String, Object>> create(@Valid RoleRequest request) {
        Role role = roleService.save(
                request.getId(),
                request.getDescription(),
                AppType.ADMIN,
                request.getOrderNo() != null ? request.getOrderNo() : roleService.getNextOrderNo(AppType.ADMIN)
        );

        roleService.updatePrivileges(role.getId(), request.getPrivilegeIds());

        Map<String, Object> response = new HashMap<>();
        response.put("message", "저장되었습니다.");
        response.put("item", Map.of("id", role.getId()));
        return ResponseEntity.ok(response);
    }

    @PutMapping("/api/adminRole/save")
    @Operation(summary = "역할 수정", description = "역할을 수정합니다")
    public ResponseEntity<Map<String, Object>> update(@Valid RoleRequest request) {
        Role role = roleService.save(
                request.getId(),
                request.getDescription(),
                AppType.ADMIN,
                request.getOrderNo()
        );

        roleService.updatePrivileges(role.getId(), request.getPrivilegeIds());

        Map<String, Object> response = new HashMap<>();
        response.put("message", "저장되었습니다.");
        response.put("item", Map.of("id", role.getId()));
        return ResponseEntity.ok(response);
    }

    @PostMapping("/api/adminRole/remove")
    @Operation(summary = "역할 삭제", description = "역할을 삭제합니다")
    public ResponseEntity<Map<String, Object>> remove(@RequestParam String id) {
        roleService.remove(id);
        Map<String, Object> response = new HashMap<>();
        response.put("message", "삭제되었습니다.");
        return ResponseEntity.ok(response);
    }

    @PostMapping("/api/adminRole/switchOrderNo")
    @Operation(summary = "역할 순서 변경", description = "역할의 정렬 순서를 변경합니다")
    public ResponseEntity<Void> switchOrderNo(@RequestBody List<Map<String, Object>> updateList) {
        for (Map<String, Object> item : updateList) {
            String id = (String) item.get("id");
            Integer orderNo = (Integer) item.get("orderNo");
            roleService.updateOrderNo(id, orderNo);
        }
        return ResponseEntity.ok().build();
    }

    // ========== User Role API ==========

    @GetMapping("/api/userRoles/list")
    @Operation(summary = "사용자 역할 목록 조회 (테이블용)", description = "사용자 역할을 플랫 리스트로 조회합니다")
    public ResponseEntity<Map<String, Object>> getUserRoleList(
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "orderNo") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDir) {

        List<Role> roles = roleService.getFilteredRoles(AppType.FRONT, keyword, sortBy, sortDir);

        Map<String, Object> response = new HashMap<>();
        response.put("content", roles.stream().map(RoleResponse::simpleFrom).collect(Collectors.toList()));
        response.put("totalElements", roles.size());
        return ResponseEntity.ok(response);
    }

    @GetMapping("/api/userRoles")
    @Operation(summary = "사용자 역할 목록 조회", description = "사용자 역할 목록을 조회합니다")
    public ResponseEntity<Map<String, Object>> getUserRoles() {
        List<Role> roles = roleService.getRolesByAppType(AppType.FRONT);

        List<RoleResponse> items = roles.stream()
                .sorted(Comparator.comparing(r -> r.getOrderNo() != null ? r.getOrderNo() : Integer.MAX_VALUE))
                .map(RoleResponse::simpleFrom)
                .collect(Collectors.toList());

        Map<String, Object> response = new HashMap<>();
        response.put("userRoles", items);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/api/userRoles/{id}")
    @Operation(summary = "사용자 역할 상세 조회", description = "사용자 역할 ID로 상세 정보를 조회합니다")
    public ResponseEntity<Map<String, Object>> getUserRole(@PathVariable String id) {
        Role role = roleService.getRoleWithPrivileges(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.ROLE_NOT_FOUND));

        Map<String, Object> response = new HashMap<>();
        response.put("userRole", RoleResponse.from(role));
        return ResponseEntity.ok(response);
    }

    @PostMapping("/api/userRoles/save")
    @Operation(summary = "사용자 역할 생성", description = "새로운 사용자 역할을 생성합니다")
    public ResponseEntity<Map<String, Object>> createUserRole(@Valid RoleRequest request) {
        Role role = roleService.save(
                request.getId(),
                request.getDescription(),
                AppType.FRONT,
                request.getOrderNo() != null ? request.getOrderNo() : roleService.getNextOrderNo(AppType.FRONT)
        );

        roleService.updatePrivileges(role.getId(), request.getPrivilegeIds());

        Map<String, Object> response = new HashMap<>();
        response.put("msg", "저장되었습니다.");
        response.put("id", role.getId());
        return ResponseEntity.ok(response);
    }

    @PutMapping("/api/userRoles/save")
    @Operation(summary = "사용자 역할 수정", description = "사용자 역할을 수정합니다")
    public ResponseEntity<Map<String, Object>> updateUserRole(@Valid RoleRequest request) {
        Role role = roleService.save(
                request.getId(),
                request.getDescription(),
                AppType.FRONT,
                request.getOrderNo()
        );

        roleService.updatePrivileges(role.getId(), request.getPrivilegeIds());

        Map<String, Object> response = new HashMap<>();
        response.put("msg", "저장되었습니다.");
        response.put("id", role.getId());
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/api/userRole/remove")
    @Operation(summary = "사용자 역할 삭제", description = "사용자 역할을 삭제합니다")
    public ResponseEntity<Map<String, Object>> removeUserRole(@RequestParam String id) {
        roleService.remove(id);
        Map<String, Object> response = new HashMap<>();
        response.put("msg", "삭제되었습니다.");
        return ResponseEntity.ok(response);
    }

    @PatchMapping("/api/userRoles/sort")
    @Operation(summary = "사용자 역할 순서 변경", description = "사용자 역할의 정렬 순서를 변경합니다")
    public ResponseEntity<Void> sortUserRoles(@RequestBody Map<String, List<Map<String, Object>>> request) {
        List<Map<String, Object>> updateList = request.get("sortUserRoles");
        if (updateList != null) {
            for (Map<String, Object> item : updateList) {
                String id = (String) item.get("id");
                Integer orderNo = (Integer) item.get("orderNo");
                roleService.updateOrderNo(id, orderNo);
            }
        }
        return ResponseEntity.ok().build();
    }
}
