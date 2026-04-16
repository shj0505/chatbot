package app.recycle.domain.chatbot.routingrule;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/chatbot/routingrules")
public class ChatbotRoutingRuleWebController {

    @GetMapping
    public String list() {
        return "chatbot/routingrule/list";
    }

    @GetMapping("/create")
    public String createForm() {
        return "chatbot/routingrule/form";
    }

    @GetMapping("/{id}")
    public String updateForm(@PathVariable Long id) {
        return "chatbot/routingrule/form";
    }
}
