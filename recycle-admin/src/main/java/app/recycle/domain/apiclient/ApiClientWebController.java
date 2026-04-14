package app.recycle.domain.apiclient;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequestMapping("/settings")
@RequiredArgsConstructor
public class ApiClientWebController {

    private final ApiClientService apiClientService;

    @GetMapping("/apiclients")
    public String list(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String status,
            @PageableDefault(sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable,
            Model model) {
        model.addAttribute("clients", apiClientService.getAll(pageable));
        model.addAttribute("keyword", keyword);
        model.addAttribute("status", status);
        return "apiclient/list";
    }

    @GetMapping("/apiclients/create")
    public String createForm(Model model) {
        return "apiclient/create";
    }

    @GetMapping("/apiclients/{id}")
    public String detail(@PathVariable String id, Model model) {
        model.addAttribute("client", apiClientService.getById(id).orElse(null));

        // 통계 정보 추가
        apiClientService.getById(id).ifPresent(client -> {
            model.addAttribute("stats", apiClientService.getClientStats(client.getClientId()));
        });

        return "apiclient/detail";
    }

    @GetMapping("/apiauditlogs")
    public String auditLogList(
            @RequestParam(required = false) String clientId,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate,
            @PageableDefault(sort = "createdAt", direction = Sort.Direction.DESC, size = 50) Pageable pageable,
            Model model) {
        model.addAttribute("logs", apiClientService.getAuditLogs(pageable));
        model.addAttribute("clientId", clientId);
        model.addAttribute("startDate", startDate);
        model.addAttribute("endDate", endDate);
        return "apiclient/auditlog";
    }
}
