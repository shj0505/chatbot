package app.recycle.domain.admin;

import app.recycle.domain.admin.dto.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/v1/admin/admins")
@RequiredArgsConstructor
@Tag(name = "Admin", description = "관리자 관리 API")
public class AdminController {

    private final AdminService adminService;

    @PostMapping
    @Operation(summary = "관리자 생성", description = "새로운 관리자를 생성합니다")
    public ResponseEntity<AdminResponse> create(@Valid @RequestBody CreateAdminRequest request) {
        Admin admin = adminService.save(request.toCommand());
        return ResponseEntity.ok(AdminResponse.from(admin));
    }

    @GetMapping("/{id}")
    @Operation(summary = "관리자 조회", description = "관리자 ID로 단건 조회합니다")
    public ResponseEntity<AdminResponse> get(@PathVariable String id) {
        return adminService.getAdmin(id)
                .map(admin -> ResponseEntity.ok(AdminResponse.from(admin)))
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping
    @Operation(summary = "관리자 목록 조회", description = "관리자 목록을 페이징하여 조회합니다")
    public ResponseEntity<Page<AdminResponse>> list(@PageableDefault(size = 20) Pageable pageable) {
        Page<AdminResponse> response = adminService.getAdmins(null, pageable)
                .map(AdminResponse::from);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{id}")
    @Operation(summary = "관리자 수정", description = "관리자 정보를 수정합니다")
    public ResponseEntity<AdminResponse> update(
            @PathVariable String id,
            @Valid @RequestBody UpdateAdminRequest request) {
        Admin admin = adminService.save(request.toCommand(id));
        return ResponseEntity.ok(AdminResponse.from(admin));
    }

    @DeleteMapping
    @Operation(summary = "관리자 삭제", description = "관리자를 삭제합니다 (소프트 삭제)")
    public ResponseEntity<Void> remove(@Valid @RequestBody RemoveAdminRequest request) {
        adminService.remove(request.getIds());
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/lock")
    @Operation(summary = "계정 잠금/해제", description = "관리자 계정을 잠금 또는 해제합니다")
    public ResponseEntity<Void> updateLock(
            @PathVariable String id,
            @RequestParam boolean locked) {
        adminService.updateAccountLock(id, locked);
        return ResponseEntity.ok().build();
    }
}
