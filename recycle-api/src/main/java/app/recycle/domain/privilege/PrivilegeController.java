package app.recycle.domain.privilege;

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
@RequestMapping("/v1/privileges")
@RequiredArgsConstructor
@Tag(name = "Privilege", description = "권한 관리 API")
public class PrivilegeController {

    private final PrivilegeService privilegeService;

    @PostMapping
    @Operation(summary = "권한 생성/수정", description = "권한을 생성하거나 수정합니다")
    public ResponseEntity<PrivilegeResponse> save(@Valid @RequestBody SavePrivilegeRequest request) {
        Privilege privilege = privilegeService.save(
                request.getId(), request.getDescription(), request.getAppType(), request.getOrderNo());
        return ResponseEntity.ok(PrivilegeResponse.from(privilege));
    }

    @GetMapping("/{id}")
    @Operation(summary = "권한 조회", description = "권한 ID로 단건 조회합니다")
    public ResponseEntity<PrivilegeResponse> get(@PathVariable String id) {
        return privilegeService.getPrivilege(id)
                .map(privilege -> ResponseEntity.ok(PrivilegeResponse.from(privilege)))
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping
    @Operation(summary = "권한 목록 조회", description = "권한 목록을 페이징하여 조회합니다")
    public ResponseEntity<Page<PrivilegeResponse>> list(@PageableDefault(size = 20) Pageable pageable) {
        Page<PrivilegeResponse> response = privilegeService.getPrivileges(null, pageable)
                .map(PrivilegeResponse::from);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/app-type/{appType}")
    @Operation(summary = "앱 타입별 권한 조회", description = "앱 타입별 권한 목록을 조회합니다")
    public ResponseEntity<List<PrivilegeResponse>> listByAppType(@PathVariable AppType appType) {
        List<PrivilegeResponse> response = privilegeService.getPrivilegesByAppType(appType).stream()
                .map(PrivilegeResponse::from)
                .collect(Collectors.toList());
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "권한 삭제", description = "권한을 삭제합니다")
    public ResponseEntity<Void> remove(@PathVariable String id) {
        privilegeService.remove(id);
        return ResponseEntity.noContent().build();
    }

    @Getter
    @Builder
    public static class PrivilegeResponse {
        private String id;
        private String description;
        private AppType appType;
        private Integer orderNo;

        public static PrivilegeResponse from(Privilege privilege) {
            return PrivilegeResponse.builder()
                    .id(privilege.getId())
                    .description(privilege.getDescription())
                    .appType(privilege.getAppType())
                    .orderNo(privilege.getOrderNo())
                    .build();
        }
    }

    @Getter
    @Setter
    @NoArgsConstructor
    public static class SavePrivilegeRequest {
        @NotBlank(message = "권한 ID는 필수입니다")
        private String id;
        private String description;
        private AppType appType;
        private Integer orderNo;
    }
}
