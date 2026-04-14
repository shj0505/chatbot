package app.recycle.domain.admin;

import app.recycle.domain.admin.dto.*;
import app.recycle.core.exception.BusinessException;
import app.recycle.core.exception.ErrorCode;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Set;

@Slf4j
@RestController
@RequiredArgsConstructor
@Tag(name = "Admin", description = "관리자 관리 API")
public class AdminController {

    private final AdminService adminService;

    @PostMapping("/api/settings/admins/create")
    @Operation(summary = "관리자 생성", description = "새로운 관리자를 생성합니다")
    public ResponseEntity<AdminResponse> create(@Valid CreateAdminRequest request) {
        Admin admin = adminService.save(request.toCommand());
        Admin savedAdmin = adminService.getAdminWithRoles(admin.getId())
                .orElseThrow(() -> new BusinessException(ErrorCode.ADMIN_NOT_FOUND));
        return ResponseEntity.ok(AdminResponse.from(savedAdmin));
    }

    @GetMapping("/api/settings/admins/{id}")
    @Operation(summary = "관리자 조회", description = "관리자 ID로 단건 조회합니다")
    public ResponseEntity<AdminResponse> get(@PathVariable String id) {
        Admin admin = adminService.getAdminWithRoles(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.ADMIN_NOT_FOUND));
        return ResponseEntity.ok(AdminResponse.from(admin));
    }

    @GetMapping("/api/settings/admins")
    @Operation(summary = "관리자 목록 조회", description = "관리자 목록을 페이징하여 조회합니다")
    public ResponseEntity<Page<AdminResponse>> list(Pageable pageable) {
        Page<AdminResponse> response = adminService.getAdmins(pageable)
                .map(AdminResponse::simpleFrom);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/api/settings/admins/update")
    @Operation(summary = "관리자 수정", description = "관리자 정보를 수정합니다")
    public ResponseEntity<AdminResponse> update(@Valid UpdateAdminRequest request) {
        Admin admin = adminService.save(request.toCommand());
        Admin savedAdmin = adminService.getAdminWithRoles(admin.getId())
                .orElseThrow(() -> new BusinessException(ErrorCode.ADMIN_NOT_FOUND));
        return ResponseEntity.ok(AdminResponse.from(savedAdmin));
    }

    @PostMapping("/api/settings/admins/remove")
    @Operation(summary = "관리자 삭제", description = "관리자를 삭제합니다 (소프트 삭제)")
    public ResponseEntity<Void> remove(@RequestParam("ids") Set<String> ids) {
        adminService.remove(ids.stream().toList());
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/api/settings/admins/{id}/lock")
    @Operation(summary = "계정 잠금/해제", description = "관리자 계정을 잠금 또는 해제합니다")
    public ResponseEntity<Void> updateLock(
            @PathVariable String id,
            @RequestParam boolean locked) {
        adminService.updateAccountLock(id, locked);
        return ResponseEntity.ok().build();
    }
}
