package app.recycle.domain.chatbot.stats;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/chatbot/stats")
public class ChatbotStatsWebController {

    @GetMapping
    public String index() {
        return "chatbot/stats/index";
    }
}