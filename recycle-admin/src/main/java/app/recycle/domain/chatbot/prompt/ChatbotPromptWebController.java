package app.recycle.domain.chatbot.prompt;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/chatbot/prompts")
public class ChatbotPromptWebController {

    @GetMapping
    public String list() {
        return "chatbot/prompt/list";
    }

    @GetMapping("/create")
    public String createForm() {
        return "chatbot/prompt/form";
    }

    @GetMapping("/{id}")
    public String updateForm(@PathVariable Long id) {
        return "chatbot/prompt/form";
    }
}
