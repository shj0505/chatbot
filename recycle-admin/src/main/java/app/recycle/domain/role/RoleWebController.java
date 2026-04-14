package app.recycle.domain.role;

import app.recycle.core.enums.AppType;
import app.recycle.domain.privilege.PrivilegeService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/settings")
@RequiredArgsConstructor
public class RoleWebController {

    private final RoleService roleService;
    private final PrivilegeService privilegeService;

    @GetMapping("/adminRoles")
    public String adminRoleList(Model model) {
        model.addAttribute("privileges", privilegeService.getPrivilegesByAppType(AppType.ADMIN));
        return "adminRole/adminRoleList";
    }

    @GetMapping("/userRoles")
    public String userRoleList(Model model) {
        model.addAttribute("privileges", privilegeService.getPrivilegesByAppType(AppType.FRONT));
        return "settings/userRoles";
    }
}
