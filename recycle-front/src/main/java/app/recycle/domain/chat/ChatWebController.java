package app.recycle.domain.chat;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/chat")
public class ChatWebController {

    @Value("${app.chat.api-base:http://localhost:8080}")
    private String chatApiBase;

    @GetMapping
    public String chatPage(Model model) {
        model.addAttribute("chatApiBase", chatApiBase);
        return "chat/chat";
    }
}
