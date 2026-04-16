package app.recycle.support.config;

import app.recycle.domain.chatbotintent.ChatbotIntent;
import app.recycle.domain.chatbotintent.ChatbotIntentRepository;
import app.recycle.domain.chatbotroutingrule.ChatbotRoutingRule;
import app.recycle.domain.chatbotroutingrule.ChatbotRoutingRuleRepository;
import app.recycle.domain.chatbotscenario.ChatbotScenario;
import app.recycle.domain.chatbotscenario.ChatbotScenarioRepository;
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
 * - ChatbotScenario (시나리오 문구)
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class ChatbotDataInitializer implements ApplicationRunner {

    private final ChatbotIntentRepository intentRepository;
    private final ChatbotRoutingRuleRepository routingRuleRepository;
    private final ChatbotScenarioRepository scenarioRepository;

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

        initIntents();
        initRoutingRules();
        initScenarios();

        log.info("Chatbot POC master data initialization completed.");
    }

    private void initIntents() {
        createIntentIfNotExists("ORDER_INQUIRY",     "주문 내역 조회", "AUTO_EXECUTE");
        createIntentIfNotExists("DELIVERY_CHANGE",   "배송일 변경",   "CONFIRM_EXECUTE");
        createIntentIfNotExists("DIET_INQUIRY",      "식단 조회",     "DATA_TRANSFORM");
        createIntentIfNotExists("NUTRITION_CONSULT", "영양 상담",     "PASS_THROUGH");
        createIntentIfNotExists("GREETING",          "인사",          "PASS_THROUGH");
    }

    private void createIntentIfNotExists(String code, String name, String actionType) {
        if (intentRepository.findById(code).isEmpty()) {
            ChatbotIntent intent = new ChatbotIntent();
            intent.setIntentCode(code);
            intent.setIntentName(name);
            intent.setActionType(actionType);
            intent.setUseYn(true);
            intentRepository.save(intent);
            log.debug("Created intent: {}", code);
        }
    }

    private void initRoutingRules() {
        String mockEndpoint = "http://localhost:8080/mock/agent/chat";

        createRoutingRuleIfNotExists("ORDER_INQUIRY",     "MOCK_AGENT", mockEndpoint, 1);
        createRoutingRuleIfNotExists("DELIVERY_CHANGE",   "MOCK_AGENT", mockEndpoint, 1);
        createRoutingRuleIfNotExists("DIET_INQUIRY",      "MOCK_AGENT", mockEndpoint, 1);
        createRoutingRuleIfNotExists("NUTRITION_CONSULT", "MOCK_AGENT", mockEndpoint, 1);
        createRoutingRuleIfNotExists("GREETING",          "MOCK_AGENT", mockEndpoint, 1);
    }

    private void createRoutingRuleIfNotExists(String intentCode, String agentCode, String agentEndpoint, int priority) {
        if (routingRuleRepository.findAll().stream().noneMatch(r -> r.getIntentCode().equals(intentCode))) {
            ChatbotRoutingRule rule = new ChatbotRoutingRule();
            rule.setIntentCode(intentCode);
            rule.setAgentCode(agentCode);
            rule.setAgentEndpoint(agentEndpoint);
            rule.setPriority(priority);
            rule.setIsActive(true);
            routingRuleRepository.save(rule);
            log.debug("Created routing rule for intent: {}", intentCode);
        }
    }

    private void initScenarios() {
        createOrUpdateScenario("greeting.head", "인사말", "greeting",
                "안녕하세요! 풀무원 디자인밀 AI 챗봇입니다. 😊\n\n" +
                "아래 주요 기능을 이용하실 수 있어요.\n\n" +
                "- 📦 **주문 내역 조회** — 최근 주문 현황을 확인합니다\n" +
                "- 🚚 **배송일 변경** — 원하는 날짜로 배송일을 조정합니다\n" +
                "- 🥗 **오늘의 식단 확인** — 식단 일기를 조회합니다\n" +
                "- 💊 **영양 상담** — 맞춤 영양 가이드를 안내합니다\n\n");

        createOrUpdateScenario("diet.tail", "시스템", "sys",
                "\n\n풀무원 디자인밀과 함께 균형 잡힌 하루를 만들어 보세요! 😊\n" +
                "식단 일기를 매일 기록하시면 맞춤 영양 분석도 받아보실 수 있습니다.");

        createOrUpdateScenario("nutrition.tail", "시스템", "sys",
                "\n\n풀무원 디자인밀의 균형 식단 서비스와 함께라면 더 쉽게 실천할 수 있어요.\n" +
                "식단 일기를 꾸준히 기록하시면 맞춤 분석도 받아보실 수 있습니다. 😊");

        createOrUpdateScenario("greeting.closing", "인사말", "greeting",
                "더 궁금한 점이 있으시면 언제든지 말씀해 주세요! 😊");

        createOrUpdateScenario("farewell.message", "시스템", "sys",
                "감사합니다! 오늘 상담은 여기까지입니다. 😊\n" +
                "더 궁금한 점이 있으시면 언제든지 다시 찾아오세요! 👋");
    }

    private void createOrUpdateScenario(String scenarioKey, String category, String type, String content) {
        scenarioRepository.findByScenarioKeyAndStatus(scenarioKey, "active").ifPresentOrElse(
                scenario -> {
                    scenario.setContent(content);
                    scenarioRepository.save(scenario);
                    log.debug("Updated scenario: {}", scenarioKey);
                },
                () -> {
                    ChatbotScenario scenario = new ChatbotScenario();
                    scenario.setScenarioKey(scenarioKey);
                    scenario.setCategory(category);
                    scenario.setType(type);
                    scenario.setContent(content);
                    scenario.setStatus("active");
                    scenarioRepository.save(scenario);
                    log.debug("Created scenario: {}", scenarioKey);
                }
        );
    }
}