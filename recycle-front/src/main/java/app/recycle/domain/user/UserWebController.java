package app.recycle.domain.user;

import app.recycle.support.security.FrontUser;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/user")
@RequiredArgsConstructor
public class UserWebController {

    private final UserService userService;

    @GetMapping("/register")
    public String registerForm(Model model) {
        return "user/register";
    }

    @GetMapping("/info")
    public String userInfo(@AuthenticationPrincipal FrontUser frontUser, Model model) {
        if (frontUser != null) {
            userService.getUser(frontUser.getId()).ifPresent(user -> model.addAttribute("user", user));
        }
        return "user/info";
    }
}
