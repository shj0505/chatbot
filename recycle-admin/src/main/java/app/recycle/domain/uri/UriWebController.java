package app.recycle.domain.uri;

import app.recycle.core.enums.AppType;
import app.recycle.domain.role.RoleService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/settings/uri")
@RequiredArgsConstructor
public class UriWebController {

    private final UriService uriService;
    private final RoleService roleService;

    @GetMapping("/ADMIN")
    public String adminUriList(Model model) {
        model.addAttribute("appType", AppType.ADMIN);
        model.addAttribute("roles", roleService.getRolesByAppType(AppType.ADMIN));
        return "uri/uriList";
    }

    @GetMapping("/FRONT")
    public String frontUriList(Model model) {
        model.addAttribute("appType", AppType.FRONT);
        model.addAttribute("roles", roleService.getRolesByAppType(AppType.FRONT));
        return "uri/uriList";
    }
}
