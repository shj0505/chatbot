package app.recycle.domain.chatbotintent;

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
public class ChatbotIntentService {

    private final ChatbotIntentRepository chatbotIntentRepository;

    public Optional<ChatbotIntent> getIntent(String intentCode) {
        return chatbotIntentRepository.findById(intentCode);
    }

    public Page<ChatbotIntent> getIntents(Specification<ChatbotIntent> spec, Pageable pageable) {
        return chatbotIntentRepository.findAll(spec, pageable);
    }

    public List<ChatbotIntent> getIntents(Specification<ChatbotIntent> spec) {
        return chatbotIntentRepository.findAll(spec);
    }

    @Transactional
    public ChatbotIntent save(ChatbotIntent intent) {
        return chatbotIntentRepository.save(intent);
    }

    @Transactional
    public void remove(List<String> ids) {
        chatbotIntentRepository.softDeleteAllByIds(getCurrentUserId(), ids);
    }

    private String getCurrentUserId() {
        try {
            return SecurityContextHolder.getContext().getAuthentication().getName();
        } catch (Exception e) {
            return "SYSTEM";
        }
    }
}
