package app.recycle.support.config;

import app.recycle.domain.chatbotintent.ChatbotIntent;
import app.recycle.domain.chatbotintent.ChatbotIntentRepository;
import app.recycle.domain.chatbotroutingrule.ChatbotRoutingRule;
import app.recycle.domain.chatbotroutingrule.ChatbotRoutingRuleRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * 챗봇 POC용 초기 데이터 생성
 * - ChatbotIntent (인텐트 마스터)
 * - ChatbotRoutingRule (라우팅 규칙)
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class ChatbotDataInitializer implements ApplicationRunner {

    private final ChatbotIntentRepository intentRepository;
    private final ChatbotRoutingRuleRepository routingRuleRepository;

    @Value("${app.initData.api:false}")
    private boolean isInitDataRequired;

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (!isInitDataRequired) {
            log.info("Chatbot data initialization skipped (app.initData.api=false)");
            return;
        }

        log.info("Initializing Chatbot POC master data...");

        // 1. 인텐트 생성
        initIntents();

        // 2. 라우팅 규칙 생성
        initRoutingRules();

        log.info("Chatbot POC master data initialization completed.");
    }

    private void initIntents() {
        createIntentIfNotExists("ORDER_INQUIRY", "주문 내역 조회", "ORDER", "AUTO_EXECUTE", "get_order_list");
        createIntentIfNotExists("DELIVERY_CHANGE", "배송일 변경", "DELIVERY", "CONFIRM_EXECUTE", "change_delivery_date");
        createIntentIfNotExists("DIET_INQUIRY", "식단 조회", "DIET", "DATA_TRANSFORM", "get_diet_diary");
        createIntentIfNotExists("NUTRITION_CONSULT", "영양 상담", "NUTRITION", "PASS_THROUGH", null);
        createIntentIfNotExists("GREETING", "인사", "CS", "PASS_THROUGH", null);
    }

    private void createIntentIfNotExists(String code, String name, String group, String actionType, String apiCode) {
        if (intentRepository.findById(code).isEmpty()) {
            ChatbotIntent intent = new ChatbotIntent();
            intent.setIntentCode(code);
            intent.setIntentName(name);
            intent.setIntentGroup(group);
            intent.setActionType(actionType);
            intent.setApiCode(apiCode);
            intent.setUseYn(true);
            intentRepository.save(intent);
            log.debug("Created intent: {}", code);
        }
    }

    private void initRoutingRules() {
        String mockEndpoint = "http://localhost:8080/mock/agent/chat";
        
        createRoutingRuleIfNotExists("ORDER_INQUIRY", "MOCK", mockEndpoint, 1);
        createRoutingRuleIfNotExists("DELIVERY_CHANGE", "MOCK", mockEndpoint, 1);
        createRoutingRuleIfNotExists("DIET_INQUIRY", "MOCK", mockEndpoint, 1);
        createRoutingRuleIfNotExists("NUTRITION_CONSULT", "MOCK", mockEndpoint, 1);
        createRoutingRuleIfNotExists("GREETING", "MOCK", mockEndpoint, 1);
    }

    private void createRoutingRuleIfNotExists(String intentCode, String targetType, String endpoint, int priority) {
        // 이미 해당 인텐트에 대한 라우팅 규칙이 있는지 확인
        if (routingRuleRepository.findAll().stream().noneMatch(r -> r.getIntentCode().equals(intentCode))) {
            ChatbotRoutingRule rule = new ChatbotRoutingRule();
            rule.setIntentCode(intentCode);
            rule.setTargetType(targetType);
            rule.setTargetEndpoint(endpoint);
            rule.setPriority(priority);
            rule.setIsActive(true);
            routingRuleRepository.save(rule);
            log.debug("Created routing rule for intent: {}", intentCode);
        }
    }
}
