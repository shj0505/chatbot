package app.recycle.domain.mock;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Mock 비즈니스 API Stub 컨트롤러
 * 풀무원 기간계 API(주문, 배송, 식단 등) 호출을 흉내냅니다.
 */
@Slf4j
@RestController
@RequestMapping("/mock/api")
@Tag(name = "Mock Business API", description = "가짜 비즈니스 API Stub")
public class MockBusinessApiController {

    @PostMapping("/{apiCode}")
    @Operation(summary = "가짜 비즈니스 API 호출", description = "apiCode에 따라 시나리오 데이터를 반환합니다.")
    public ResponseEntity<Map<String, Object>> callApi(
            @PathVariable String apiCode,
            @RequestBody(required = false) Map<String, Object> params) {

        log.info("Mock Business API called: {} (params: {})", apiCode, params);

        Map<String, Object> response = new HashMap<>();

        switch (apiCode) {
            case "get_order_list":
                response.put("status", "success");
                response.put("orders", buildOrderList());
                break;

            case "change_delivery_date":
                response.put("status", "success");
                response.put("message", "배송일이 성공적으로 변경되었습니다.");
                response.put("changedDate", (params != null && params.get("targetDate") != null) ? params.get("targetDate") : "2026-04-17");
                break;

            case "get_diet_diary":
                response.put("status", "success");
                response.put("diets", buildDietList());
                break;

            default:
                response.put("status", "success");
                response.put("message", "API 호출이 성공적으로 완료되었습니다.");
                break;
        }

        return ResponseEntity.ok(response);
    }

    private List<Map<String, Object>> buildOrderList() {
        List<Map<String, Object>> orders = new ArrayList<>();
        
        Map<String, Object> order1 = new HashMap<>();
        order1.put("orderId", "ORD-2026-0310");
        order1.put("product", "단백질 강화 식단 (2주)");
        order1.put("date", "2026.03.10");
        order1.put("amount", "152,000원");
        order1.put("status", "배송준비중");
        order1.put("statusCode", "preparing");
        orders.add(order1);

        Map<String, Object> order2 = new HashMap<>();
        order2.put("orderId", "ORD-2026-0308");
        order2.put("product", "7일 균형 식단 A코스");
        order2.put("date", "2026.03.08");
        order2.put("amount", "89,000원");
        order2.put("status", "배송완료");
        order2.put("statusCode", "done");
        order2.put("courier", "CJ대한통운");
        order2.put("trackingNo", "123456789012");
        orders.add(order2);

        return orders;
    }

    private List<Map<String, Object>> buildDietList() {
        List<Map<String, Object>> diets = new ArrayList<>();
        
        Map<String, Object> diet1 = new HashMap<>();
        diet1.put("mealTime", "아침");
        diet1.put("menu", "두부 샐러드 & 견과류");
        diet1.put("calories", "320kcal");
        diets.add(diet1);

        Map<String, Object> diet2 = new HashMap<>();
        diet2.put("mealTime", "점심");
        diet2.put("menu", "현미 잡곡밥 & 닭가슴살 채소볶음");
        diet2.put("calories", "540kcal");
        diets.add(diet2);

        return diets;
    }
}
