package app.recycle.support.web.util;

import app.recycle.domain.uri.model.GetUriAncestry;
import app.recycle.support.web.interceptor.model.URITopLevelVO;
import lombok.RequiredArgsConstructor;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Component;

import java.util.List;

@Component("tmplUtil")
@RequiredArgsConstructor
public class TmplUtil {

    private final MessageSource messageSource;

    /**
     * 하위 메뉴 중 네비게이션에 표시할 항목이 있는지 확인
     */
    public boolean shouldDisplaySubNodes(List<URITopLevelVO> uriList) {
        if (uriList == null || uriList.isEmpty()) {
            return false;
        }
        return uriList.stream().anyMatch(uri -> Boolean.TRUE.equals(uri.getShowOnNavi()));
    }

    /**
     * URI 목록 중 findId와 매칭되는 URI가 있는지 확인 (Thymeleaf용)
     */
    public boolean containsCurrentURI(List<GetUriAncestry> uriList, String findId) {
        if (uriList == null || findId == null) {
            return false;
        }
        return uriList.stream().anyMatch(node -> node.getId().equals(findId));
    }

    /**
     * URI 제목 조회 (메시지 번들에서 조회, 없으면 기본 텍스트 반환)
     */
    public String getUriTitle(GetUriAncestry uri) {
        if (uri == null) {
            return "";
        }

        try {
            String message = messageSource.getMessage(
                    uri.getId(),
                    null,
                    LocaleContextHolder.getLocale());
            return message != null && !message.isEmpty() ? message : uri.getText();
        } catch (Exception e) {
            return uri.getText() != null ? uri.getText() : "";
        }
    }
}
