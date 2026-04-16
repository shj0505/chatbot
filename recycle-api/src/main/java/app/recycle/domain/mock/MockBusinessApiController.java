package app.recycle.domain.mock;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * Mock 비즈니스 API Stub 컨트롤러
 * 풀무원 기간계 API(주문, 배송, 식단 등) 호출을 흉내냅니다.
 * 실제 로직은 MockBusinessApiService에 위임합니다.
 */
@RestController
@RequestMapping("/mock/api")
@RequiredArgsConstructor
@Tag(name = "Mock Business API", description = "가짜 비즈니스 API Stub")
public class MockBusinessApiController {

    private final MockBusinessApiService mockBusinessApiService;

    @PostMapping("/{apiCode}")
    @Operation(summary = "가짜 비즈니스 API 호출", description = "apiCode에 따라 시나리오 데이터를 반환합니다.")
    public ResponseEntity<Map<String, Object>> callApi(
            @PathVariable String apiCode,
            @RequestBody(required = false) Map<String, Object> params) {
        return ResponseEntity.ok(mockBusinessApiService.call(apiCode, params));
    }
}
