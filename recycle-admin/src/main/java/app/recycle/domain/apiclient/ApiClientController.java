package app.recycle.domain.apiclient;

import app.recycle.domain.apiclient.dto.ApiClientRequest;
import app.recycle.domain.apiclient.dto.ApiClientResponse;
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

import java.util.Map;
import java.util.Set;

@Slf4j
@RestController
@RequiredArgsConstructor
@Tag(name = "API Client", description = "API 클라이언트 관리 API")
public class ApiClientController {

    private final ApiClientService apiClientService;

    @GetMapping("/api/settings/apiclients")
    @Operation(summary = "API Client 목록 조회", description = "API Client 목록을 페이징하여 조회합니다")
    public ResponseEntity<Page<ApiClientResponse>> list(Pageable pageable) {
        Page<ApiClientResponse> response = apiClientService.getAll(pageable)
                .map(ApiClientResponse::simpleFrom);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/api/settings/apiclients/{id}")
    @Operation(summary = "API Client 조회", description = "API Client를 단건 조회합니다")
    public ResponseEntity<ApiClientResponse> get(@PathVariable String id) {
        ApiClient client = apiClientService.getById(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.ENTITY_NOT_FOUND, "API Client를 찾을 수 없습니다."));
        return ResponseEntity.ok(ApiClientResponse.from(client));
    }

    @PostMapping("/api/settings/apiclients/create")
    @Operation(summary = "API Client 생성", description = "새로운 API Client를 생성합니다. 생성 시 Client Secret이 반환됩니다.")
    public ResponseEntity<ApiClientResponse> create(@Valid @RequestBody ApiClientRequest request) {
        ApiClientService.ApiClientCreateResult result = apiClientService.create(request);
        return ResponseEntity.ok(ApiClientResponse.withSecret(result.client(), result.rawSecret()));
    }

    @PutMapping("/api/settings/apiclients/update")
    @Operation(summary = "API Client 수정", description = "API Client 정보를 수정합니다")
    public ResponseEntity<ApiClientResponse> update(@Valid @RequestBody ApiClientRequest request) {
        if (request.getId() == null) {
            throw new BusinessException(ErrorCode.INVALID_INPUT_VALUE, "ID가 필요합니다.");
        }
        ApiClient client = apiClientService.update(request.getId(), request);
        return ResponseEntity.ok(ApiClientResponse.from(client));
    }

    @PostMapping("/api/settings/apiclients/remove")
    @Operation(summary = "API Client 삭제", description = "API Client를 삭제합니다")
    public ResponseEntity<Void> remove(@RequestParam("ids") Set<String> ids) {
        apiClientService.delete(ids.stream().toList());
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/api/settings/apiclients/{id}/status")
    @Operation(summary = "상태 변경", description = "API Client 상태를 변경합니다 (ACTIVE, INACTIVE, BLOCKED)")
    public ResponseEntity<Void> updateStatus(
            @PathVariable String id,
            @RequestParam String status) {
        apiClientService.updateStatus(id, status);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/api/settings/apiclients/{id}/reset-secret")
    @Operation(summary = "시크릿 재발급", description = "Client Secret을 재발급합니다. 기존 토큰은 무효화됩니다.")
    public ResponseEntity<Map<String, String>> resetSecret(@PathVariable String id) {
        String newSecret = apiClientService.resetClientSecret(id);
        return ResponseEntity.ok(Map.of(
                "clientSecret", newSecret,
                "message", "새로운 Client Secret이 발급되었습니다. 이 값은 다시 확인할 수 없으니 안전하게 보관하세요."
        ));
    }

    @GetMapping("/api/settings/apiclients/{id}/stats")
    @Operation(summary = "클라이언트 통계", description = "API Client의 최근 24시간 통계를 조회합니다")
    public ResponseEntity<ApiClientService.ClientStats> getStats(@PathVariable String id) {
        ApiClient client = apiClientService.getById(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.ENTITY_NOT_FOUND, "API Client를 찾을 수 없습니다."));
        return ResponseEntity.ok(apiClientService.getClientStats(client.getClientId()));
    }
}
