package app.recycle.domain.user;

import app.recycle.domain.role.RoleService;
import app.recycle.domain.uicode.UICodeService;
import app.recycle.support.web.SearchRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/settings/users")
@RequiredArgsConstructor
public class UserWebController {

    private final UserService userService;
    private final RoleService roleService;
    private final UICodeService uiCodeService;

    @GetMapping
    public String list(@ModelAttribute("reqVO") SearchRequest reqVO, Model model) {
        model.addAttribute("pageRows", uiCodeService.getChildCodes("code.pageable.rows"));
        model.addAttribute("roles", roleService.getAllRoles());
        return "settings/users";
    }

    @GetMapping("/{id}")
    public String detail(@PathVariable String id, Model model) {
        model.addAttribute("id", id);
        model.addAttribute("user", userService.getUser(id).orElse(null));
        model.addAttribute("roles", roleService.getAllRoles());
        model.addAttribute("reqVO", new SearchRequest());
        return "settings/users/{id}";
    }
}
