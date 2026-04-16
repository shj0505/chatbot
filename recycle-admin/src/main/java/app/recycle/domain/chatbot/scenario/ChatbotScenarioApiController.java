package app.recycle.domain.chatbot.scenario;

import app.recycle.domain.chatbot.scenario.dto.ChatbotScenarioCreateRequest;
import app.recycle.domain.chatbot.scenario.dto.ChatbotScenarioResponse;
import app.recycle.domain.chatbot.scenario.dto.ChatbotScenarioUpdateRequest;
import app.recycle.domain.chatbotscenario.ChatbotScenario;
import app.recycle.domain.chatbotscenario.ChatbotScenarioService;
import jakarta.persistence.criteria.Predicate;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/api/admin/chatbot/scenarios")
@RequiredArgsConstructor
public class ChatbotScenarioApiController {

    private final ChatbotScenarioService chatbotScenarioService;

    @GetMapping
    public Page<ChatbotScenarioResponse> list(
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "200") int size) {

        Specification<ChatbotScenario> spec = buildSpec(category, keyword);
        PageRequest pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.ASC, "scenarioKey"));
        return chatbotScenarioService.getScenarios(spec, pageable).map(ChatbotScenarioResponse::new);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ChatbotScenarioResponse create(@Valid @RequestBody ChatbotScenarioCreateRequest req) {
        ChatbotScenario scenario = new ChatbotScenario();
        scenario.setScenarioKey(req.scenarioKey());
        scenario.setCategory(req.category());
        scenario.setType(req.type());
        scenario.setContent(req.content());
        scenario.setStatus("active");
        return new ChatbotScenarioResponse(chatbotScenarioService.save(scenario));
    }

    @PutMapping("/{id}")
    public ChatbotScenarioResponse update(@PathVariable Long id,
                                          @Valid @RequestBody ChatbotScenarioUpdateRequest req) {
        ChatbotScenario scenario = chatbotScenarioService.getScenario(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        scenario.setContent(req.content());
        if (req.status() != null && !req.status().isBlank()) {
            scenario.setStatus(req.status());
        }
        return new ChatbotScenarioResponse(chatbotScenarioService.save(scenario));
    }

    @PatchMapping("/{id}/status")
    public ChatbotScenarioResponse updateStatus(@PathVariable Long id,
                                                @RequestBody java.util.Map<String, String> body) {
        ChatbotScenario scenario = chatbotScenarioService.getScenario(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        String newStatus = body.get("status");
        if (newStatus != null && !newStatus.isBlank()) {
            scenario.setStatus(newStatus);
        }
        return new ChatbotScenarioResponse(chatbotScenarioService.save(scenario));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        chatbotScenarioService.remove(List.of(id));
        return ResponseEntity.noContent().build();
    }

    private Specification<ChatbotScenario> buildSpec(String category, String keyword) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (category != null && !category.isBlank()) {
                predicates.add(cb.equal(root.get("category"), category));
            }
            if (keyword != null && !keyword.isBlank()) {
                String pattern = "%" + keyword + "%";
                predicates.add(cb.or(
                        cb.like(root.get("scenarioKey"), pattern),
                        cb.like(root.get("content"), pattern)
                ));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}
