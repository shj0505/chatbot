package app.recycle.domain.home;

import app.recycle.support.security.AdminUser;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;
import java.util.stream.Collectors;

@Controller
public class HomeController {

    @GetMapping("/")
    public String home(@AuthenticationPrincipal AdminUser adminUser, Model model) {
        model.addAttribute("user", adminUser);

        if (adminUser != null) {
            List<String> roles = adminUser.getAuthorities().stream()
                    .map(GrantedAuthority::getAuthority)
                    .collect(Collectors.toList());
            model.addAttribute("loginUserRoles", roles);
        }

        return "home/home";
    }
}
