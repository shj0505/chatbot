package app.recycle.domain.mock;

import app.recycle.domain.mock.dto.AiAgentResponseDto;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Mock AI Agent 비즈니스 로직
 * 키워드 기반으로 actionType 분기 응답을 생성합니다.
 */
@Slf4j
@Service
public class MockAgentService {

    public AiAgentResponseDto processChat(String sessionId, String content) {
        String sid = sessionId != null ? sessionId : "sess_" + UUID.randomUUID().toString().substring(0, 8);
        String messageId = "msg_" + UUID.randomUUID().toString().substring(0, 8);
        String text = content != null ? content : "";

        log.info("Mock AI Agent received: {} (session: {})", text, sid);

        if (text.contains("주문") || text.contains("내역")) {
            return buildOrderInquiry(sid, messageId);
        }
        if (text.contains("배송") || text.contains("변경")) {
            return buildDeliveryChange(sid, messageId);
        }
        // "상담", "영양", "추천" 키워드가 있으면 유형 A(PASS_THROUGH)로 우선 처리
        if (text.contains("상담") || text.contains("영양") || text.contains("추천")) {
            return buildNutritionConsult(sid, messageId);
        }
        if (text.contains("식단") || text.contains("조회")) {
            return buildDietInquiry(sid, messageId);
        }
        return buildDefaultGreeting(sid, messageId);
    }

    private AiAgentResponseDto buildOrderInquiry(String sid, String msgId) {
        return AiAgentResponseDto.builder()
                .sessionId(sid).messageId(msgId)
                .intentCode("ORDER_INQUIRY").actionType("AUTO_EXECUTE")
                .agentId("CS_AGENT")
                .confidence(0.98)
                .message("최근 주문 내역을 불러왔어요.")
                .apiAction(AiAgentResponseDto.ApiAction.builder()
                        .apiCode("get_order_list").params(new HashMap<>()).build())
                .build();
    }

    private AiAgentResponseDto buildDeliveryChange(String sid, String msgId) {
        Map<String, Object> slots = new HashMap<>();
        slots.put("targetDate", null);
        return AiAgentResponseDto.builder()
                .sessionId(sid).messageId(msgId)
                .intentCode("DELIVERY_CHANGE").actionType("CONFIRM_EXECUTE")
                .agentId("CS_AGENT")
                .confidence(0.95)
                .message("배송일을 변경해 드릴게요. 변경하실 날짜를 선택해 주세요.")
                .confirmMessage("선택하신 날짜로 배송일을 변경할까요?")
                .slots(slots)
                .apiAction(AiAgentResponseDto.ApiAction.builder()
                        .apiCode("change_delivery_date").build())
                .build();
    }

    private AiAgentResponseDto buildDietInquiry(String sid, String msgId) {
        String today = LocalDate.now().toString();
        Map<String, Object> slots = new HashMap<>();
        slots.put("date", today);
        Map<String, Object> params = new HashMap<>();
        params.put("date", today);
        return AiAgentResponseDto.builder()
                .sessionId(sid).messageId(msgId)
                .intentCode("DIET_INQUIRY").actionType("DATA_TRANSFORM")
                .agentId("CS_AGENT")
                .confidence(0.92)
                .message("오늘의 식단 정보를 확인해 드릴게요.")
                .slots(slots)
                .apiAction(AiAgentResponseDto.ApiAction.builder()
                        .apiCode("get_diet_diary").params(params).build())
                .build();
    }

    private AiAgentResponseDto buildNutritionConsult(String sid, String msgId) {
        return AiAgentResponseDto.builder()
                .sessionId(sid).messageId(msgId)
                .intentCode("NUTRITION_CONSULT").actionType("PASS_THROUGH")
                .agentId("NUTRITION_AGENT")
                .confidence(0.88)
                .message("균형 잡힌 식단을 위해 탄수화물 50-60%, 단백질 15-20%, 지방 20-30% 비율을 권장합니다.\n" +
                         "단백질은 일반 성인 기준 체중(kg) × 0.8g, 운동 중이라면 × 1.2-1.6g이 적합합니다.\n" +
                         "현미·고구마·귀리 같은 복합 탄수화물과 닭가슴살·두부·계란 같은 양질의 단백질 위주로 드시는 것을 추천드려요.")
                .build();
    }

    private AiAgentResponseDto buildDefaultGreeting(String sid, String msgId) {
        return AiAgentResponseDto.builder()
                .sessionId(sid).messageId(msgId)
                .intentCode("GREETING").actionType("PASS_THROUGH")
                .agentId("CS_AGENT")
                .confidence(1.0)
                .message("안녕하세요! 풀무원 디자인밀 AI 챗봇입니다.")
                .build();
    }
}
