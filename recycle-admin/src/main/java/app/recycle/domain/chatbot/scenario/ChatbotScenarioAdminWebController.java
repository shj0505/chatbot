package app.recycle.domain.chatbot.scenario;

import app.recycle.domain.chatbotintent.ChatbotIntentService;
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
    private final ChatbotIntentService chatbotIntentService;

    @GetMapping
    public String list() {
        return "chatbot/scenario/list";
    }

    @GetMapping("/create")
    public String createForm(Model model) {
        model.addAttribute("intents", chatbotIntentService.getIntents(null));
        return "chatbot/scenario/form";
    }

    @GetMapping("/{id}")
    public String updateForm(@PathVariable Long id, Model model) {
        model.addAttribute("scenario", chatbotScenarioService.getScenario(id).orElse(null));
        model.addAttribute("intents", chatbotIntentService.getIntents(null));
        return "chatbot/scenario/form";
    }
}
