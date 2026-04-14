package app.recycle.domain.chatbotscenario;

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
public class ChatbotScenarioService {

    private final ChatbotScenarioRepository chatbotScenarioRepository;

    public Optional<ChatbotScenario> getScenario(Long id) {
        return chatbotScenarioRepository.findById(id);
    }

    public Optional<ChatbotScenario> getActiveScenario(String intentCode) {
        return chatbotScenarioRepository.findFirstByIntentCodeAndIsActiveTrueOrderByVersionDesc(intentCode);
    }

    public Page<ChatbotScenario> getScenarios(Specification<ChatbotScenario> spec, Pageable pageable) {
        return chatbotScenarioRepository.findAll(spec, pageable);
    }

    public List<ChatbotScenario> getScenarios(Specification<ChatbotScenario> spec) {
        return chatbotScenarioRepository.findAll(spec);
    }

    @Transactional
    public ChatbotScenario save(ChatbotScenario scenario) {
        return chatbotScenarioRepository.save(scenario);
    }

    @Transactional
    public void remove(List<Long> ids) {
        chatbotScenarioRepository.softDeleteAllByIds(getCurrentUserId(), ids);
    }

    private String getCurrentUserId() {
        try {
            return SecurityContextHolder.getContext().getAuthentication().getName();
        } catch (Exception e) {
            return "SYSTEM";
        }
    }
}
