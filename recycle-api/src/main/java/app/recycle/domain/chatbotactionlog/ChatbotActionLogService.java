package app.recycle.domain.chatbotactionlog;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ChatbotActionLogService {

    private final ChatbotActionLogRepository chatbotActionLogRepository;

    public Optional<ChatbotActionLog> getActionLog(Long id) {
        return chatbotActionLogRepository.findById(id);
    }

    public List<ChatbotActionLog> getActionLogsBySession(String sessionId) {
        return chatbotActionLogRepository.findAllBySessionIdOrderByCreatedAtAsc(sessionId);
    }

    public List<ChatbotActionLog> getActionLogsByMessage(Long messageId) {
        return chatbotActionLogRepository.findAllByChatbotMessageId(messageId);
    }

    public Page<ChatbotActionLog> getActionLogs(Specification<ChatbotActionLog> spec, Pageable pageable) {
        return chatbotActionLogRepository.findAll(spec, pageable);
    }

    @Transactional
    public ChatbotActionLog save(ChatbotActionLog actionLog) {
        return chatbotActionLogRepository.save(actionLog);
    }
}
