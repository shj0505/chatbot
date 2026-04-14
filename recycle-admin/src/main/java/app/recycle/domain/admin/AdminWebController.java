package app.recycle.domain.admin;

import app.recycle.domain.role.RoleService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/settings/admins")
@RequiredArgsConstructor
public class AdminWebController {

    private final AdminService adminService;
    private final RoleService roleService;

    @GetMapping
    public String list(@PageableDefault(sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable,
                       Model model) {
        model.addAttribute("admins", adminService.getAdmins(pageable));
        return "admin/list";
    }

    @GetMapping("/create")
    public String createForm(Model model) {
        model.addAttribute("roles", roleService.getAllRoles());
        return "admin/create";
    }

    @GetMapping("/{id}")
    public String detail(@PathVariable String id, Model model) {
        model.addAttribute("admin", adminService.getAdminWithRoles(id).orElse(null));
        model.addAttribute("roles", roleService.getAllRoles());
        return "admin/detail";
    }
}
