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

    public Optional<ChatbotMessage> getMessageByMessageId(String messageId) {
        return chatbotMessageRepository.findByMessageId(messageId);
    }

    public List<ChatbotMessage> getMessagesBySession(String sessionId) {
        return chatbotMessageRepository.findAllBySessionIdOrderByCreatedAtAsc(sessionId);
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
