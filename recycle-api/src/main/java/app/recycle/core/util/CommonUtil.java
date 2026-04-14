package app.recycle.core.util;

import app.recycle.support.security.SocialUser;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.oauth2.core.user.DefaultOAuth2User;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.ArrayList;
import java.util.List;

public class CommonUtil {

    private CommonUtil() {
        // Utility class
    }

    /**
     * 문자열의 마지막 lastChar 를 제거 후 반환
     *
     * @param str 문자열
     * @param lastChar 제거할 마지막 문자
     * @return 마지막 문자가 제거된 문자열
     */
    public static String removeLastChar(String str, String lastChar) {
        if (str == null) return "";
        return str.endsWith(lastChar) ? str.substring(0, str.length() - lastChar.length()) : str;
    }

    /**
     * Ajax 요청 여부 판단
     *
     * @param request HttpServletRequest
     * @return boolean
     */
    public static boolean isAjaxRequest(HttpServletRequest request) {
        return "XMLHttpRequest".equals(request.getHeader("X-Requested-With"));
    }

    public static String getClientIP(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");

        if (ip == null) ip = request.getHeader("Proxy-Client-IP");
        if (ip == null) ip = request.getHeader("WL-Proxy-Client-IP");
        if (ip == null) ip = request.getHeader("HTTP_CLIENT_IP");
        if (ip == null) ip = request.getHeader("HTTP_X_FORWARDED_FOR");
        if (ip == null) ip = request.getRemoteAddr();

        return ip;
    }

    public static String getLoginUsername() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null) return null;

        Object principal = authentication.getPrincipal();
        String username = null;

        if (principal instanceof UserDetails) {
            username = ((UserDetails) principal).getUsername();
        } else if (principal instanceof DefaultOAuth2User) {
            SocialUser socialUser = (SocialUser) principal;
            username = socialUser.getUsername();
        }

        return username;
    }

    public static HttpServletRequest getRequest() {
        HttpServletRequest request = null;
        if (RequestContextHolder.getRequestAttributes() != null) {
            request = ((ServletRequestAttributes) RequestContextHolder.getRequestAttributes()).getRequest();
        }
        return request;
    }

    @SuppressWarnings("unchecked")
    public static void addFlashAlertMessages(HttpSession session, String msg) {
        List<String> flashMessages =
                session.getAttribute("flashAlertMessages") != null
                        ? (List<String>) session.getAttribute("flashAlertMessages")
                        : new ArrayList<>();

        flashMessages.add(msg);
        session.setAttribute("flashAlertMessages", flashMessages);
    }
}
