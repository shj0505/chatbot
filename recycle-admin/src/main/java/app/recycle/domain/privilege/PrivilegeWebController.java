package app.recycle.domain.privilege;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/settings")
@RequiredArgsConstructor
public class PrivilegeWebController {

    private final PrivilegeService privilegeService;

    @GetMapping("/adminPrivilege")
    public String adminPrivilegeList(Model model) {
        return "privilege/privilegeList";
    }

    @GetMapping("/userPrivilege")
    public String userPrivilegeList(Model model) {
        return "settings/userPrivilege";
    }
}
