package app.recycle.domain.chatbot.apilog;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/chatbot/apilogs")
public class ChatbotApiLogWebController {

    @GetMapping
    public String list() {
        return "chatbot/apilog/list";
    }
}
