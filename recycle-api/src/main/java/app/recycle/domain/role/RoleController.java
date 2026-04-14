package app.recycle.domain.role;

import app.recycle.core.enums.AppType;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/v1/roles")
@RequiredArgsConstructor
@Tag(name = "Role", description = "역할 관리 API")
public class RoleController {

    private final RoleService roleService;

    @PostMapping
    @Operation(summary = "역할 생성/수정", description = "역할을 생성하거나 수정합니다")
    public ResponseEntity<RoleResponse> save(@Valid @RequestBody SaveRoleRequest request) {
        Role role = roleService.save(request.getId(), request.getDescription(), request.getAppType(), request.getOrderNo());
        return ResponseEntity.ok(RoleResponse.from(role));
    }

    @GetMapping("/{id}")
    @Operation(summary = "역할 조회", description = "역할 ID로 단건 조회합니다")
    public ResponseEntity<RoleResponse> get(@PathVariable String id) {
        return roleService.getRole(id)
                .map(role -> ResponseEntity.ok(RoleResponse.from(role)))
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping
    @Operation(summary = "역할 목록 조회", description = "역할 목록을 페이징하여 조회합니다")
    public ResponseEntity<Page<RoleResponse>> list(@PageableDefault(size = 20) Pageable pageable) {
        Page<RoleResponse> response = roleService.getRoles(null, pageable)
                .map(RoleResponse::from);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/app-type/{appType}")
    @Operation(summary = "앱 타입별 역할 조회", description = "앱 타입별 역할 목록을 조회합니다")
    public ResponseEntity<List<RoleResponse>> listByAppType(@PathVariable AppType appType) {
        List<RoleResponse> response = roleService.getRolesByAppType(appType).stream()
                .map(RoleResponse::from)
                .collect(Collectors.toList());
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "역할 삭제", description = "역할을 삭제합니다")
    public ResponseEntity<Void> remove(@PathVariable String id) {
        roleService.remove(id);
        return ResponseEntity.noContent().build();
    }

    @Getter
    @Builder
    public static class RoleResponse {
        private String id;
        private String description;
        private AppType appType;
        private Integer orderNo;

        public static RoleResponse from(Role role) {
            return RoleResponse.builder()
                    .id(role.getId())
                    .description(role.getDescription())
                    .appType(role.getAppType())
                    .orderNo(role.getOrderNo())
                    .build();
        }
    }

    @Getter
    @Setter
    @NoArgsConstructor
    public static class SaveRoleRequest {
        @NotBlank(message = "역할 ID는 필수입니다")
        private String id;
        private String description;
        private AppType appType;
        private Integer orderNo;
    }
}
