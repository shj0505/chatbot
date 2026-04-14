package app.recycle.domain.chatbotroutingrule;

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
public class ChatbotRoutingRuleService {

    private final ChatbotRoutingRuleRepository chatbotRoutingRuleRepository;

    public Optional<ChatbotRoutingRule> getRoutingRule(Long id) {
        return chatbotRoutingRuleRepository.findById(id);
    }

    public List<ChatbotRoutingRule> getActiveRulesByIntentCode(String intentCode) {
        return chatbotRoutingRuleRepository.findAllByIntentCodeAndIsActiveTrueOrderByPriorityAsc(intentCode);
    }

    public Page<ChatbotRoutingRule> getRoutingRules(Specification<ChatbotRoutingRule> spec, Pageable pageable) {
        return chatbotRoutingRuleRepository.findAll(spec, pageable);
    }

    public List<ChatbotRoutingRule> getRoutingRules(Specification<ChatbotRoutingRule> spec) {
        return chatbotRoutingRuleRepository.findAll(spec);
    }

    @Transactional
    public ChatbotRoutingRule save(ChatbotRoutingRule routingRule) {
        return chatbotRoutingRuleRepository.save(routingRule);
    }

    @Transactional
    public void remove(List<Long> ids) {
        chatbotRoutingRuleRepository.softDeleteAllByIds(getCurrentUserId(), ids);
    }

    private String getCurrentUserId() {
        try {
            return SecurityContextHolder.getContext().getAuthentication().getName();
        } catch (Exception e) {
            return "SYSTEM";
        }
    }
}
