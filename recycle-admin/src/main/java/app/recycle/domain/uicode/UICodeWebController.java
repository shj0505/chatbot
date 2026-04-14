package app.recycle.domain.uicode;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/settings/uicode")
@RequiredArgsConstructor
public class UICodeWebController {

    private final UICodeService uiCodeService;

    @GetMapping
    public String list(Model model) {
        return "uiCode/uiCodeList";
    }
}
