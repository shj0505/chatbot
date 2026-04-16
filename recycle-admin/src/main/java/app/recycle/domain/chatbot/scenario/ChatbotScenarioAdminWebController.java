package app.recycle.domain.chatbot.scenario;

import app.recycle.domain.chatbotscenario.ChatbotScenarioService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/chatbot/scenarios")
@RequiredArgsConstructor
public class ChatbotScenarioAdminWebController {

    private final ChatbotScenarioService chatbotScenarioService;

    @GetMapping
    public String list() {
        return "chatbot/scenario/list";
    }

    @GetMapping("/{id}")
    public String updateForm(@PathVariable Long id, Model model) {
        model.addAttribute("scenario", chatbotScenarioService.getScenario(id).orElse(null));
        return "chatbot/scenario/form";
    }
}
