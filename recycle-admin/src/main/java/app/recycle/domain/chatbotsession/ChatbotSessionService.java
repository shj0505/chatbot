package app.recycle.domain.chatbotsession;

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
public class ChatbotSessionService {

    private final ChatbotSessionRepository chatbotSessionRepository;

    public Optional<ChatbotSession> getSession(String sessionId) {
        return chatbotSessionRepository.findById(sessionId);
    }

    public Page<ChatbotSession> getSessions(Specification<ChatbotSession> spec, Pageable pageable) {
        return chatbotSessionRepository.findAll(spec, pageable);
    }

    public List<ChatbotSession> getSessions(Specification<ChatbotSession> spec) {
        return chatbotSessionRepository.findAll(spec);
    }

    @Transactional
    public ChatbotSession save(ChatbotSession session) {
        return chatbotSessionRepository.save(session);
    }

    @Transactional
    public void remove(List<String> ids) {
        chatbotSessionRepository.softDeleteAllByIds(getCurrentUserId(), ids);
    }

    private String getCurrentUserId() {
        try {
            return SecurityContextHolder.getContext().getAuthentication().getName();
        } catch (Exception e) {
            return "SYSTEM";
        }
    }
}
