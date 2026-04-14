package app.recycle.support.web.interceptor;

import app.recycle.domain.uri.UriService;
import app.recycle.core.enums.AppType;
import app.recycle.domain.uri.URICurrentMatching;
import app.recycle.domain.uri.URITopLevelVO;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.ModelAndView;

@Component
@RequiredArgsConstructor
@Slf4j
public class AdminURIInterceptor implements HandlerInterceptor {

    private final UriService uriService;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
            throws Exception {
        String requestURI = request.getRequestURI();

        URICurrentMatching currentURI = uriService.getCurrentMatch(AppType.ADMIN, requestURI);
        if (currentURI == null) {
            // URI가 등록되지 않은 경우 - 일단 통과시킴 (에러 페이지 등)
            log.debug("No matching URI found for: {}", requestURI);
        }

        request.setAttribute("currentURI", currentURI);
        return true;
    }

    @Override
    public void postHandle(
            HttpServletRequest request,
            HttpServletResponse response,
            Object handler,
            ModelAndView modelAndView)
            throws Exception {

        if (modelAndView == null) {
            return;
        }

        // AJAX 요청이 아닌 경우에만 메뉴 데이터 추가
        if (!isAjaxRequest(request)) {
            // 최상위 메뉴 트리
            URITopLevelVO topNode = uriService.getTopLevelUri(AppType.ADMIN);
            modelAndView.addObject("topNode", topNode);

            // 현재 URI 정보
            if (modelAndView.getModelMap().getAttribute("currentURI") == null) {
                modelAndView.addObject("currentURI", request.getAttribute("currentURI"));
            }

            // 메뉴 계층 구조 (breadcrumb)
            modelAndView.addObject(
                    "menuHierarchy",
                    uriService.getUriAncestry(AppType.ADMIN, request.getRequestURI())
            );
        }
    }

    private boolean isAjaxRequest(HttpServletRequest request) {
        String xRequestedWith = request.getHeader("X-Requested-With");
        return "XMLHttpRequest".equals(xRequestedWith);
    }
}
