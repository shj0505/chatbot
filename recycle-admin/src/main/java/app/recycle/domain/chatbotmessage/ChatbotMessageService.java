package app.recycle.domain.chatbotmessage;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ChatbotMessageService {

    private final ChatbotMessageRepository chatbotMessageRepository;

    public Optional<ChatbotMessage> getMessage(Long id) {
        return chatbotMessageRepository.findById(id);
    }

    public List<ChatbotMessage> getMessagesBySession(String sessionId) {
        return chatbotMessageRepository.findAllBySessionIdOrderByCreatedAtAsc(sessionId);
    }

    /** 세션 목록에 대한 마지막 메시지 배치 조회 (sessionId → ChatbotMessage 맵) */
    public java.util.Map<String, ChatbotMessage> getLastMessageMapBySessionIds(List<String> sessionIds) {
        if (sessionIds == null || sessionIds.isEmpty()) return java.util.Collections.emptyMap();
        return chatbotMessageRepository.findLastMessagesBySessionIds(sessionIds)
                .stream()
                .collect(java.util.stream.Collectors.toMap(
                        ChatbotMessage::getSessionId,
                        m -> m,
                        (a, b) -> a
                ));
    }

    public Page<ChatbotMessage> getMessages(Specification<ChatbotMessage> spec, Pageable pageable) {
        return chatbotMessageRepository.findAll(spec, pageable);
    }

    @Transactional
    public ChatbotMessage save(ChatbotMessage message) {
        return chatbotMessageRepository.save(message);
    }

    @Transactional
    public void remove(List<Long> ids) {
        chatbotMessageRepository.softDeleteAllByIds(getCurrentUserId(), ids);
    }

    private String getCurrentUserId() {
        try {
            return SecurityContextHolder.getContext().getAuthentication().getName();
        } catch (Exception e) {
            return "SYSTEM";
        }
    }
}
