package app.recycle.domain.mock;

import app.recycle.domain.mock.dto.AiAgentResponseDto;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Mock AI Agent Stub 컨트롤러
 * 사용자 입력 키워드에 따라 A/B/C/D 유형의 가짜 AI 응답을 반환합니다.
 */
@Slf4j
@RestController
@RequestMapping("/mock/agent")
@Tag(name = "Mock AI Agent", description = "가짜 AI 에이전트 Stub")
public class MockAiAgentController {

    @PostMapping("/chat")
    @Operation(summary = "Mock AI 대화", description = "키워드 기반으로 가짜 AI 응답을 반환합니다.")
    public AiAgentResponseDto chat(@RequestBody ChatRequest request) {
        String content = request.getContent() != null ? request.getContent() : "";
        String sessionId = request.getSessionId() != null ? request.getSessionId() : "sess_" + UUID.randomUUID().toString().substring(0, 8);
        String messageId = "msg_" + UUID.randomUUID().toString().substring(0, 8);

        log.info("Mock AI Agent received: {} (session: {})", content, sessionId);

        // 1. 주문 조회 (C유형 - AUTO_EXECUTE)
        if (content.contains("주문") || content.contains("내역")) {
            return buildOrderInquiry(sessionId, messageId);
        } 
        
        // 2. 배송일 변경 (D유형 - CONFIRM_EXECUTE)
        if (content.contains("배송") || content.contains("변경")) {
            return buildDeliveryChange(sessionId, messageId);
        } 
        
        // 3. 식단 조회 (B유형 - DATA_TRANSFORM)
        if (content.contains("식단") || content.contains("조회")) {
            return buildDietInquiry(sessionId, messageId);
        } 
        
        // 4. 영양 상담 (A유형 - PASS_THROUGH)
        if (content.contains("상담") || content.contains("영양")) {
            return buildNutritionConsult(sessionId, messageId);
        }

        // 기본 인사 (A유형)
        return buildDefaultGreeting(sessionId, messageId);
    }

    private AiAgentResponseDto buildOrderInquiry(String sessId, String msgId) {
        return AiAgentResponseDto.builder()
                .sessionId(sessId)
                .messageId(msgId)
                .intentCode("ORDER_INQUIRY")
                .actionType("AUTO_EXECUTE")
                .confidence(0.98)
                .message("최근 주문 내역을 불러왔어요.")
                .apiAction(AiAgentResponseDto.ApiAction.builder()
                        .apiCode("get_order_list")
                        .params(new HashMap<>())
                        .build())
                .build();
    }

    private AiAgentResponseDto buildDeliveryChange(String sessId, String msgId) {
        Map<String, Object> slots = new HashMap<>();
        slots.put("targetDate", null);

        return AiAgentResponseDto.builder()
                .sessionId(sessId)
                .messageId(msgId)
                .intentCode("DELIVERY_CHANGE")
                .actionType("CONFIRM_EXECUTE")
                .confidence(0.95)
                .message("배송일을 변경해 드릴게요. 변경하실 날짜를 선택해 주세요.")
                .confirmMessage("선택하신 날짜로 배송일을 변경할까요?")
                .slots(slots)
                .apiAction(AiAgentResponseDto.ApiAction.builder()
                        .apiCode("change_delivery_date")
                        .build())
                .build();
    }

    private AiAgentResponseDto buildDietInquiry(String sessId, String msgId) {
        return AiAgentResponseDto.builder()
                .sessionId(sessId)
                .messageId(msgId)
                .intentCode("DIET_INQUIRY")
                .actionType("DATA_TRANSFORM")
                .confidence(0.92)
                .message("오늘의 식단 정보를 확인해 드릴게요.")
                .apiAction(AiAgentResponseDto.ApiAction.builder()
                        .apiCode("get_diet_diary")
                        .build())
                .build();
    }

    private AiAgentResponseDto buildNutritionConsult(String sessId, String msgId) {
        return AiAgentResponseDto.builder()
                .sessionId(sessId)
                .messageId(msgId)
                .intentCode("NUTRITION_CONSULT")
                .actionType("PASS_THROUGH")
                .confidence(0.88)
                .message("전문 영양사와의 상담을 연결해 드릴까요? 아니면 현재 식단에 대한 분석이 필요하신가요?")
                .build();
    }

    private AiAgentResponseDto buildDefaultGreeting(String sessId, String msgId) {
        return AiAgentResponseDto.builder()
                .sessionId(sessId)
                .messageId(msgId)
                .intentCode("GREETING")
                .actionType("PASS_THROUGH")
                .confidence(1.0)
                .message("안녕하세요! 풀무원 디자인밀 AI 챗봇입니다. 주문 조회, 배송 변경, 식단 상담 등 무엇을 도와드릴까요?")
                .build();
    }

    @Data
    public static class ChatRequest {
        private String sessionId;
        private String content;
    }
}
