package app.recycle.support.web.util;

import app.recycle.domain.admin.AdminRole;
import app.recycle.domain.uri.GetUriAncestry;
import app.recycle.domain.uri.URITopLevelVO;
import lombok.RequiredArgsConstructor;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.Set;

@Component
@RequiredArgsConstructor
public class TmplUtil {

    private final MessageSource messageSource;

    public boolean shouldDisplaySubNodes(List<URITopLevelVO> uriList) {
        if (uriList == null || uriList.isEmpty()) {
            return false;
        }
        for (URITopLevelVO uri : uriList) {
            if (uri.getShowOnNavi() != null && uri.getShowOnNavi()) {
                return true;
            }
        }
        return false;
    }

    public boolean containsCurrentURI(List<GetUriAncestry> uriList, String findId) {
        if (uriList == null || findId == null) {
            return false;
        }
        return uriList.stream().anyMatch(node -> node.getId().equals(findId));
    }

    public String getUriTitle(GetUriAncestry uri) {
        if (uri == null) {
            return "";
        }
        String message = getMessage(uri.getId());
        return StringUtils.hasText(message) ? message : uri.getText();
    }

    private String getMessage(String code) {
        try {
            return messageSource.getMessage(code, null, LocaleContextHolder.getLocale());
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * 관리자가 특정 역할을 가지고 있는지 확인
     */
    public boolean hasRole(Set<AdminRole> adminRoles, String roleId) {
        if (adminRoles == null || roleId == null) {
            return false;
        }
        return adminRoles.stream()
                .anyMatch(ar -> ar.getRole() != null && roleId.equals(ar.getRole().getId()));
    }
}
