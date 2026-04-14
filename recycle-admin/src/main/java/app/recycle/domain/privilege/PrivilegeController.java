package app.recycle.domain.privilege;

import app.recycle.core.enums.AppType;
import app.recycle.core.enums.SaveType;
import app.recycle.domain.privilege.dto.PrivilegeRequest;
import app.recycle.domain.privilege.dto.PrivilegeResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class PrivilegeController {

    private final PrivilegeService privilegeService;

    @GetMapping("/admin/privilege")
    public ResponseEntity<List<PrivilegeResponse>> getAdminPrivileges() {
        return ResponseEntity.ok(privilegeService.findByAppType(AppType.ADMIN));
    }

    @GetMapping("/admin/privilege/{id}")
    public ResponseEntity<PrivilegeResponse> getAdminPrivilege(@PathVariable String id) {
        return ResponseEntity.ok(privilegeService.findById(id));
    }

    @PostMapping("/admin/privilege")
    public ResponseEntity<Void> createAdminPrivilege(@Valid @RequestBody PrivilegeRequest request) {
        request.setAppType(AppType.ADMIN);
        privilegeService.save(request, SaveType.CREATE);
        return ResponseEntity.ok().build();
    }

    @PutMapping("/admin/privilege/{id}")
    public ResponseEntity<Void> updateAdminPrivilege(
            @PathVariable String id,
            @Valid @RequestBody PrivilegeRequest request) {
        request.setId(id);
        request.setAppType(AppType.ADMIN);
        privilegeService.save(request, SaveType.UPDATE);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/admin/privilege/{id}")
    public ResponseEntity<Void> deleteAdminPrivilege(@PathVariable String id) {
        privilegeService.delete(id);
        return ResponseEntity.ok().build();
    }

    @PutMapping("/admin/privilege/order")
    public ResponseEntity<Void> updateAdminPrivilegeOrder(@RequestBody List<String> ids) {
        privilegeService.updateOrder(ids);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/user/privilege")
    public ResponseEntity<List<PrivilegeResponse>> getUserPrivileges() {
        return ResponseEntity.ok(privilegeService.findByAppType(AppType.FRONT));
    }

    @GetMapping("/user/privilege/{id}")
    public ResponseEntity<PrivilegeResponse> getUserPrivilege(@PathVariable String id) {
        return ResponseEntity.ok(privilegeService.findById(id));
    }

    @PostMapping("/user/privilege")
    public ResponseEntity<Void> createUserPrivilege(@Valid @RequestBody PrivilegeRequest request) {
        request.setAppType(AppType.FRONT);
        privilegeService.save(request, SaveType.CREATE);
        return ResponseEntity.ok().build();
    }

    @PutMapping("/user/privilege/{id}")
    public ResponseEntity<Void> updateUserPrivilege(
            @PathVariable String id,
            @Valid @RequestBody PrivilegeRequest request) {
        request.setId(id);
        request.setAppType(AppType.FRONT);
        privilegeService.save(request, SaveType.UPDATE);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/user/privilege/{id}")
    public ResponseEntity<Void> deleteUserPrivilege(@PathVariable String id) {
        privilegeService.delete(id);
        return ResponseEntity.ok().build();
    }

    @PutMapping("/user/privilege/order")
    public ResponseEntity<Void> updateUserPrivilegeOrder(@RequestBody List<String> ids) {
        privilegeService.updateOrder(ids);
        return ResponseEntity.ok().build();
    }
}
