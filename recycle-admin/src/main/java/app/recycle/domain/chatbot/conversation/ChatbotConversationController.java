package app.recycle.domain.chatbot.conversation;

import app.recycle.domain.chatbot.conversation.dto.ChatbotMessageResponse;
import app.recycle.domain.chatbot.conversation.dto.ChatbotSessionResponse;
import app.recycle.domain.chatbotactionlog.ChatbotActionLog;
import app.recycle.domain.chatbotactionlog.ChatbotActionLogService;
import app.recycle.domain.chatbotmessage.ChatbotMessage;
import app.recycle.domain.chatbotmessage.ChatbotMessageService;
import app.recycle.domain.chatbotsession.ChatbotSession;
import app.recycle.domain.chatbotsession.ChatbotSessionService;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import jakarta.persistence.criteria.Subquery;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/admin/chatbot")
@RequiredArgsConstructor
public class ChatbotConversationController {

    private final ChatbotSessionService chatbotSessionService;
    private final ChatbotMessageService chatbotMessageService;
    private final ChatbotActionLogService chatbotActionLogService;

    /**
     * 세션 목록 (페이징 + 날짜·인텐트 필터)
     * R1 ~ R3
     */
    @GetMapping("/sessions")
    public Page<ChatbotSessionResponse> getSessions(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate,
            @RequestParam(required = false) String intentCode,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String q) {

        PageRequest pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<ChatbotSession> sessions = chatbotSessionService.getSessions(
                buildSpec(startDate, endDate, intentCode, status, q), pageable);

        // 마지막 메시지 배치 조회 (N+1 방지)
        List<String> sessionIds = sessions.stream()
                .map(ChatbotSession::getSessionId)
                .collect(Collectors.toList());
        Map<String, ChatbotMessage> lastMsgMap = chatbotMessageService.getLastMessageMapBySessionIds(sessionIds);

        return sessions.map(s -> new ChatbotSessionResponse(s, lastMsgMap.get(s.getSessionId())));
    }

    /**
     * 세션 메시지 목록 (시간순)
     * DATA_TRANSFORM/AUTO_EXECUTE 메시지는 chatbot_action_log.response_data를 apiResponse로 포함.
     */
    @GetMapping("/sessions/{id}/messages")
    public List<ChatbotMessageResponse> getMessages(@PathVariable String id) {
        List<ChatbotMessage> messages = chatbotMessageService.getMessagesBySession(id);

        // chatbot_message.id → action_log 매핑 (메시지 1개당 로그 최대 1건 가정)
        Map<Long, ChatbotActionLog> logByMsgId = chatbotActionLogService.getActionLogsBySession(id)
                .stream()
                .filter(log -> log.getChatbotMessageId() != null)
                .collect(Collectors.toMap(
                        ChatbotActionLog::getChatbotMessageId,
                        l -> l,
                        (a, b) -> a  // 중복 시 첫 번째 우선
                ));

        return messages.stream()
                .map(m -> new ChatbotMessageResponse(m, logByMsgId.get(m.getId())))
                .toList();
    }

    private Specification<ChatbotSession> buildSpec(
            String startDate, String endDate, String intentCode, String status, String q) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (startDate != null && !startDate.isBlank()) {
                try {
                    predicates.add(cb.greaterThanOrEqualTo(
                            root.get("createdAt"), LocalDate.parse(startDate).atStartOfDay()));
                } catch (DateTimeParseException ignored) { }
            }
            if (endDate != null && !endDate.isBlank()) {
                try {
                    predicates.add(cb.lessThan(
                            root.get("createdAt"), LocalDate.parse(endDate).plusDays(1).atStartOfDay()));
                } catch (DateTimeParseException ignored) { }
            }
            if (intentCode != null && !intentCode.isBlank()) {
                Subquery<String> sub = query.subquery(String.class);
                Root<ChatbotMessage> msgRoot = sub.from(ChatbotMessage.class);
                sub.select(msgRoot.get("sessionId"))
                        .where(cb.equal(msgRoot.get("intentCode"), intentCode));
                predicates.add(root.get("sessionId").in(sub));
            }
            if (status != null && !status.isBlank()) {
                predicates.add(cb.equal(root.get("status"), status));
            }
            if (q != null && !q.isBlank()) {
                String like = "%" + q + "%";
                predicates.add(cb.or(
                        cb.like(root.get("sessionId"), like),
                        cb.like(root.get("userId"), like)
                ));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}
