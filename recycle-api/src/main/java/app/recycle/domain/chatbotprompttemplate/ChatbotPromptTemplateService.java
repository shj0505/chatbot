package app.recycle.domain.chatbotprompttemplate;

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
public class ChatbotPromptTemplateService {

    private final ChatbotPromptTemplateRepository chatbotPromptTemplateRepository;

    public Optional<ChatbotPromptTemplate> getTemplate(Long id) {
        return chatbotPromptTemplateRepository.findById(id);
    }

    public Optional<ChatbotPromptTemplate> getTemplateByCode(String templateCode) {
        return chatbotPromptTemplateRepository.findByTemplateCode(templateCode);
    }

    public Optional<ChatbotPromptTemplate> getActiveTemplate() {
        return chatbotPromptTemplateRepository.findFirstByIsActiveTrueOrderByVersionDesc();
    }

    public Page<ChatbotPromptTemplate> getTemplates(Specification<ChatbotPromptTemplate> spec, Pageable pageable) {
        return chatbotPromptTemplateRepository.findAll(spec, pageable);
    }

    public List<ChatbotPromptTemplate> getTemplates(Specification<ChatbotPromptTemplate> spec) {
        return chatbotPromptTemplateRepository.findAll(spec);
    }

    @Transactional
    public ChatbotPromptTemplate save(ChatbotPromptTemplate template) {
        return chatbotPromptTemplateRepository.save(template);
    }

    @Transactional
    public void remove(List<Long> ids) {
        chatbotPromptTemplateRepository.softDeleteAllByIds(getCurrentUserId(), ids);
    }

    private String getCurrentUserId() {
        try {
            return SecurityContextHolder.getContext().getAuthentication().getName();
        } catch (Exception e) {
            return "SYSTEM";
        }
    }
}
