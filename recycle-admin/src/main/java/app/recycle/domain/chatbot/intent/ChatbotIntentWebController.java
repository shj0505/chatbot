package app.recycle.domain.chatbot.intent;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/chatbot/intents")
public class ChatbotIntentWebController {

    @GetMapping
    public String list() {
        return "chatbot/intent/list";
    }

    @GetMapping("/create")
    public String createForm() {
        return "chatbot/intent/form";
    }

    @GetMapping("/{id}")
    public String updateForm(@PathVariable String id) {
        return "chatbot/intent/form";
    }
}
