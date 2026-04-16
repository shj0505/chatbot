package app.recycle.domain.chat;

import app.recycle.domain.chat.dto.ChatMessageResponse;
import app.recycle.domain.chat.dto.ChatRequest;
import app.recycle.domain.chatbotactionlog.ChatbotActionLog;
import app.recycle.domain.chatbotactionlog.ChatbotActionLogService;
import app.recycle.domain.chatbotintent.ChatbotIntentService;
import app.recycle.domain.chatbotmessage.ChatbotMessage;
import app.recycle.domain.chatbotmessage.ChatbotMessageService;
import app.recycle.domain.chatbotscenario.ChatbotScenarioService;
import app.recycle.domain.chatbotsession.ChatbotSession;
import app.recycle.domain.chatbotsession.ChatbotSessionService;
import app.recycle.domain.mock.MockAgentService;
import app.recycle.domain.mock.MockBusinessApiService;
import app.recycle.domain.mock.dto.AiAgentResponseDto;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.http.codec.ServerSentEvent;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.scheduler.Schedulers;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

/**
 * 채팅 스트리밍 서비스
 * ERD_설계.md 기준 전체 흐름:
 * session 조회/생성 → USER 메시지 저장 → Mock Agent 호출
 * → chatbot_intent 조회 → PASS_THROUGH: SSE 토큰 스트리밍
 * → DATA_TRANSFORM/AUTO_EXECUTE: Mock API 호출 + actionLog 저장 + action 단일 이벤트
 * → CONFIRM_EXECUTE: confirm 이벤트 전송
 *
 * 시나리오 문구는 스트림에 섞지 않는다.
 * - 인사말/종료 멘트: GET /api/chat/greeting 응답으로 FE 고정 영역에 표시
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ChatService {

    private final MockAgentService mockAgentService;
    private final MockBusinessApiService mockBusinessApiService;
    private final ChatbotSessionService sessionService;
    private final ChatbotMessageService messageService;
    private final ChatbotIntentService intentService;
    private final ChatbotScenarioService scenarioService;
    private final ChatbotActionLogService actionLogService;
    private final ChatMemory chatMemory;
    private final ObjectMapper objectMapper;

    /**
     * SSE 스트리밍 이벤트 규약
     * meta   → 전체 AgentResponse JSON (모든 타입)
     * token  → 텍스트 청크 (PASS_THROUGH 전용, 60ms 간격)
     * action → 전체 AgentResponse JSON (non-PASS_THROUGH 전용, apiResponse 포함)
     * done   → 스트림 종료 신호
     */
    public Flux<ServerSentEvent<String>> streamChat(ChatRequest request) {
        // 1. 세션 조회 또는 생성
        ChatbotSession session = getOrCreateSession(request.getSessionId(), request.getUserId());
        String sessionId = session.getSessionId();

        // 2. USER 메시지 DB 저장 (동기)
        String userMsgId = "msg_" + UUID.randomUUID().toString().substring(0, 8);
        saveMessage(sessionId, userMsgId, "USER", request.getContent(), null, null, null, null, null, null);

        // 3. Spring AI ChatMemory에 USER 메시지 추가
        chatMemory.add(sessionId, new UserMessage(request.getContent()));

        // 4. Mock Agent 호출
        AiAgentResponseDto agentResp = mockAgentService.processChat(sessionId, request.getContent());

        // 5. chatbot_intent DB 조회로 actionType 확인 (Mock 응답보다 DB 우선)
        String actionType = intentService.getIntent(agentResp.getIntentCode())
                .map(i -> i.getActionType())
                .orElse(agentResp.getActionType());

        String metaJson = toJson(agentResp);
        ServerSentEvent<String> metaEvent = sse("meta", metaJson);

        final String finalSessionId = sessionId;

        if ("PASS_THROUGH".equals(actionType)) {
            return buildPassThroughFlux(agentResp, actionType, metaEvent, finalSessionId);
        } else {
            return buildActionFlux(agentResp, actionType, metaEvent, finalSessionId);
        }
    }

    /**
     * PASS_THROUGH: AI 응답 텍스트를 SSE 토큰으로 스트리밍.
     * 시나리오 문구는 스트림에 포함하지 않는다.
     * done 이후 tail 시나리오가 있으면 tail 이벤트를 추가한다.
     */
    private Flux<ServerSentEvent<String>> buildPassThroughFlux(
            AiAgentResponseDto agentResp, String actionType,
            ServerSentEvent<String> metaEvent, String sessionId) {

        String streamText = agentResp.getMessage() != null ? agentResp.getMessage() : "";

        String[] tokens = streamText.split("(?<=[\\s\\n])|(?=[\\n])");
        StringBuilder assembled = new StringBuilder();

        Flux<ServerSentEvent<String>> tokenFlux = Flux.fromArray(tokens)
                .delayElements(Duration.ofMillis(60), Schedulers.boundedElastic())
                .doOnNext(assembled::append)
                .map(t -> sse("token", t));

        Flux<ServerSentEvent<String>> doneFlux = Flux.just(sse("done", ""))
                .doOnNext(ignored -> CompletableFuture.runAsync(() -> {
                    String text = assembled.toString();
                    saveMessage(sessionId, agentResp.getMessageId(), "ASSISTANT", text,
                            agentResp.getIntentCode(), actionType,
                            agentResp.getConfidence() != null ? agentResp.getConfidence().floatValue() : null,
                            agentResp.getSlots(), agentResp.getConfirmMessage(), "SUCCESS"); // PASS_THROUGH는 항상 SUCCESS
                    chatMemory.add(sessionId, new AssistantMessage(text));
                    updateSessionLastMessage(sessionId);
                }));

        return Flux.concat(Flux.just(metaEvent), tokenFlux, doneFlux);
    }

    /**
     * non-PASS_THROUGH (B, C, D):
     * - DATA_TRANSFORM / AUTO_EXECUTE: Mock API 호출 → apiResponse 포함 → chatbot_action_log 저장
     * - CONFIRM_EXECUTE: confirm 이벤트 전송 (API 호출 없음)
     */
    private Flux<ServerSentEvent<String>> buildActionFlux(
            AiAgentResponseDto agentResp, String actionType,
            ServerSentEvent<String> metaEvent, String sessionId) {

        // Mock API 호출 결과를 done 이벤트 처리 시 action log에 사용하기 위해 보관
        final String[] apiCallContext = { null, null }; // [apiCode, finalStatus]
        final Map<String, Object>[] apiCallData = new Map[]{ null, null }; // [params, apiResult]
        final int[] apiElapsed = { 0 };
        String responseStatus = "SUCCESS";

        if (("DATA_TRANSFORM".equals(actionType) || "AUTO_EXECUTE".equals(actionType))
                && agentResp.getApiAction() != null) {
            String apiCode = agentResp.getApiAction().getApiCode();
            Map<String, Object> params = agentResp.getApiAction().getParams();
            long start = System.currentTimeMillis();
            try {
                Map<String, Object> apiResult = mockBusinessApiService.call(apiCode, params);
                agentResp.setApiResponse(apiResult);
                apiCallContext[0] = apiCode;
                apiCallData[0] = params;
                apiCallData[1] = apiResult;
                apiElapsed[0] = (int) (System.currentTimeMillis() - start);
            } catch (Exception e) {
                log.warn("Mock API call failed: apiCode={}, error={}", apiCode, e.getMessage());
                responseStatus = "ERROR";
                apiCallContext[0] = apiCode;
                apiCallData[0] = params;
                apiElapsed[0] = (int) (System.currentTimeMillis() - start);
            }
        }

        final String finalStatus = responseStatus;
        String actionJson = toJson(agentResp);

        // done 이벤트에서 메시지 저장 후 action log 저장 (msgId FK 순서 보장)
        Flux<ServerSentEvent<String>> doneFlux = Flux.just(sse("done", ""))
                .doOnNext(ignored -> CompletableFuture.runAsync(() -> {
                    ChatbotMessage saved = saveMessage(sessionId, agentResp.getMessageId(), "ASSISTANT",
                            agentResp.getMessage(), agentResp.getIntentCode(), actionType,
                            agentResp.getConfidence() != null ? agentResp.getConfidence().floatValue() : null,
                            agentResp.getSlots(), agentResp.getConfirmMessage(), finalStatus);
                    chatMemory.add(sessionId, new AssistantMessage(
                            agentResp.getMessage() != null ? agentResp.getMessage() : ""));
                    updateSessionLastMessage(sessionId);
                    // action log: 메시지 저장 완료 후 msgId FK와 함께 저장
                    if (apiCallContext[0] != null) {
                        int statusCode = "SUCCESS".equals(finalStatus) ? 200 : 500;
                        saveActionLog(sessionId, saved != null ? saved.getId() : null,
                                apiCallContext[0], "EXECUTE",
                                apiCallData[0], apiCallData[1], statusCode, apiElapsed[0]);
                    }
                    // CONFIRM_EXECUTE 1단계: CONFIRM 로그 저장 (API 호출 없음)
                    if ("CONFIRM_EXECUTE".equals(actionType) && agentResp.getApiAction() != null) {
                        saveActionLog(sessionId, saved != null ? saved.getId() : null,
                                agentResp.getApiAction().getApiCode(), "CONFIRM",
                                agentResp.getSlots(), null, 200, 0);
                    }
                }));

        return Flux.concat(Flux.just(metaEvent), Flux.just(sse("action", actionJson)), doneFlux);
    }

    /**
     * 인사말 + 하단 고정 문구 조회.
     * greeting.head → 인사말, greeting.closing → 채팅창 하단 고정 멘트.
     */
    public Map<String, String> getGreetingData(String sessionId) {
        String welcome = scenarioService.getActiveScenario("greeting.head")
                .map(s -> s.getContent())
                .orElse("");
        String closing = scenarioService.getActiveScenario("greeting.closing")
                .map(s -> s.getContent())
                .orElse("");

        // 세션이 있고, 인사말이 활성 상태이며, 아직 메시지가 없는 새 세션이면 SYSTEM 메시지로 저장
        if (sessionId != null && !sessionId.isBlank() && !welcome.isBlank()) {
            final String msg = welcome;
            CompletableFuture.runAsync(() -> {
                if (messageService.getMessagesBySession(sessionId).isEmpty()) {
                    saveMessage(sessionId,
                            "msg_" + UUID.randomUUID().toString().substring(0, 8),
                            "SYSTEM", msg, null, null, null, null, null, "SUCCESS");
                }
            });
        }

        return Map.of("message", welcome, "closingMessage", closing);
    }

    /**
     * 세션 대화 이력 조회.
     * 채팅 창 재진입 시 이전 메시지를 시간순으로 반환한다.
     */
    public List<ChatMessageResponse> getSessionMessages(String sessionId) {
        return messageService.getMessagesBySession(sessionId).stream()
                .map(msg -> {
                    Map<String, Object> apiResponse = null;
                    boolean isExecuted = false;
                    if (msg.getId() != null) {
                        List<ChatbotActionLog> logs = actionLogService.getActionLogsByMessage(msg.getId());
                        if ("DATA_TRANSFORM".equals(msg.getActionType()) || "AUTO_EXECUTE".equals(msg.getActionType())) {
                            apiResponse = logs.stream()
                                    .filter(log -> "EXECUTE".equals(log.getActionStep()))
                                    .findFirst()
                                    .map(ChatbotActionLog::getResponseData)
                                    .orElse(null);
                        } else if ("CONFIRM_EXECUTE".equals(msg.getActionType())) {
                            isExecuted = logs.stream()
                                    .anyMatch(log -> "EXECUTE".equals(log.getActionStep()));
                        }
                    }
                    return ChatMessageResponse.from(msg, apiResponse, isExecuted);
                })
                .toList();
    }

    /**
     * CONFIRM_EXECUTE 2단계: 사용자 승인 후 비즈니스 API 호출.
     * - messageId로 DB에서 slots 조회 (FE에서 파라미터 재전송 없음, 보안 설계)
     * - slots.targetDate가 null인 경우에만 FE 선택값(selectedDate) 사용
     * - EXECUTE action log 저장, 중복 실행 방지
     */
    public Map<String, Object> executeConfirmAction(String messageId, String selectedDate) {
        ChatbotMessage msg = messageService.getMessageByMessageId(messageId)
                .orElseThrow(() -> new IllegalArgumentException("Message not found: " + messageId));

        List<ChatbotActionLog> logs = actionLogService.getActionLogsByMessage(msg.getId());

        // 중복 실행 방지
        boolean alreadyExecuted = logs.stream()
                .anyMatch(log -> "EXECUTE".equals(log.getActionStep()));
        if (alreadyExecuted) {
            return Map.of("status", "already_executed");
        }

        // CONFIRM 로그에서 apiCode 조회
        String apiCode = logs.stream()
                .filter(l -> "CONFIRM".equals(l.getActionStep()))
                .findFirst()
                .map(ChatbotActionLog::getApiCode)
                .orElse("change_delivery_date");

        // 파라미터 구성: DB slots 우선, targetDate null이면 FE 선택값 사용
        Map<String, Object> params = msg.getSlots() != null
                ? new HashMap<>(msg.getSlots()) : new HashMap<>();
        if (params.get("targetDate") == null && selectedDate != null) {
            params.put("targetDate", selectedDate);
        }

        long start = System.currentTimeMillis();
        Map<String, Object> apiResult;
        int statusCode = 200;
        try {
            apiResult = mockBusinessApiService.call(apiCode, params);
        } catch (Exception e) {
            log.warn("executeConfirmAction API call failed: apiCode={}, error={}", apiCode, e.getMessage());
            statusCode = 500;
            apiResult = Map.of("status", "error", "message", e.getMessage());
        }
        int elapsed = (int) (System.currentTimeMillis() - start);

        saveActionLog(msg.getSessionId(), msg.getId(), apiCode, "EXECUTE",
                params, apiResult, statusCode, elapsed);

        return apiResult;
    }

    /**
     * 대화 종료 메시지 조회.
     * farewell.message 시나리오를 반환한다.
     */
    public Map<String, String> getFarewellData(String sessionId) {
        String msg = scenarioService.getActiveScenario("farewell.message")
                .map(s -> s.getContent())
                .orElse("");

        // 세션이 있으면 세션 EXPIRED 처리. 종료 메시지가 활성 상태인 경우에만 저장.
        if (sessionId != null && !sessionId.isBlank()) {
            final String farewell = msg;
            CompletableFuture.runAsync(() -> {
                if (!farewell.isBlank()) {
                    saveMessage(sessionId,
                            "msg_" + UUID.randomUUID().toString().substring(0, 8),
                            "SYSTEM", farewell, null, null, null, null, null, "SUCCESS");
                }
                sessionService.getSession(sessionId).ifPresent(s -> {
                    s.setStatus("EXPIRED");
                    sessionService.save(s);
                });
            });
        }

        return Map.of("message", msg);
    }

    // ── 내부 헬퍼 ──────────────────────────────────────────────────────

    private ChatbotSession getOrCreateSession(String sessionId, String userId) {
        if (sessionId != null && !sessionId.isBlank()) {
            return sessionService.getSession(sessionId)
                    .map(s -> {
                        if (s.getUserId() == null && userId != null) {
                            s.setUserId(userId);
                            return sessionService.save(s);
                        }
                        return s;
                    })
                    .orElseGet(() -> createSession(sessionId, userId));
        }
        return createSession("sess_" + UUID.randomUUID().toString().substring(0, 8), userId);
    }

    private ChatbotSession createSession(String sessionId, String userId) {
        ChatbotSession session = new ChatbotSession();
        session.setSessionId(sessionId);
        session.setUserId(userId);
        session.setStatus("ACTIVE");
        session.setLastMessageAt(LocalDateTime.now());
        return sessionService.save(session);
    }

    /** 메시지 저장 후 저장된 엔티티(id 포함)를 반환 — action log FK 연결에 사용 */
    private ChatbotMessage saveMessage(String sessionId, String messageId, String role, String content,
                                       String intentCode, String actionType, Float confidence,
                                       Map<String, Object> slots, String confirmMessage, String responseStatus) {
        ChatbotMessage msg = new ChatbotMessage();
        msg.setSessionId(sessionId);
        msg.setMessageId(messageId);
        msg.setRole(role);
        msg.setContent(content);
        msg.setIntentCode(intentCode);
        msg.setActionType(actionType);
        msg.setConfidence(confidence);
        msg.setResponseStatus(responseStatus);
        msg.setSlots(slots);
        msg.setConfirmMessage(confirmMessage);
        return messageService.save(msg);
    }

    private void saveActionLog(String sessionId, Long chatbotMessageId, String apiCode, String actionStep,
                               Map<String, Object> requestData, Map<String, Object> responseData,
                               int statusCode, int elapsedMs) {
        ChatbotActionLog log = new ChatbotActionLog();
        log.setSessionId(sessionId);
        log.setChatbotMessageId(chatbotMessageId);
        log.setApiCode(apiCode);
        log.setActionStep(actionStep);
        log.setRequestData(requestData);
        log.setResponseData(responseData);
        log.setStatusCode(statusCode);
        log.setElapsedMs(elapsedMs);
        actionLogService.save(log);
    }

    private void updateSessionLastMessage(String sessionId) {
        sessionService.getSession(sessionId).ifPresent(s -> {
            s.setLastMessageAt(LocalDateTime.now());
            sessionService.save(s);
        });
    }

    private ServerSentEvent<String> sse(String event, String data) {
        return ServerSentEvent.<String>builder()
                .event(event)
                .data(data)
                .build();
    }

    private String toJson(Object obj) {
        try {
            return objectMapper.writeValueAsString(obj);
        } catch (JsonProcessingException e) {
            log.warn("JSON serialization failed", e);
            return "{}";
        }
    }
}
