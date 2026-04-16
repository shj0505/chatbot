package app.recycle.domain.chatbotmessage;

import app.recycle.domain.uicode.UICodeService;
import app.recycle.support.web.SearchRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/admin/chatbotmessage")
@RequiredArgsConstructor
public class ChatbotMessageWebController {

    private final ChatbotMessageService chatbotMessageService;
    private final UICodeService uiCodeService;

    @GetMapping("/list")
    public String list(@ModelAttribute("paramDto") SearchRequest paramDto, Model model) {
        Specification<ChatbotMessage> spec = Specification.where(null);

        // 검색어 필터 (세션 ID 또는 본문 내용)
        if (StringUtils.hasText(paramDto.getSearchValue())) {
            String searchValue = "%" + paramDto.getSearchValue() + "%";
            spec = spec.and((root, query, cb) ->
                    cb.or(
                            cb.like(root.get("sessionId"), searchValue),
                            cb.like(root.get("content"), searchValue)
                    )
            );
        }

        // 인텐트 코드 필터
        if (StringUtils.hasText(paramDto.getSearchAppType())) {
            spec = spec.and((root, query, cb) ->
                    cb.equal(root.get("intentCode"), paramDto.getSearchAppType()));
        }

        // 정렬 및 페이징
        Sort sort = Sort.by(Sort.Direction.DESC, "createdAt");
        Pageable pageable = PageRequest.of(paramDto.getPage(), paramDto.getSize(), sort);
        Page<ChatbotMessage> listOutput = chatbotMessageService.getMessages(spec, pageable);

        model.addAttribute("listOutput", listOutput);
        model.addAttribute("pageRows", uiCodeService.getChildCodes("code.pageable.rows"));

        return "chatbot/conversation/list";
    }
}
