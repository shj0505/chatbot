package app.recycle.support.web.interceptor;

import app.recycle.core.enums.AppType;
import app.recycle.domain.uri.URIService;
import app.recycle.domain.uri.model.GetTopLevelUri;
import app.recycle.domain.uri.model.URICurrentMatching;
import app.recycle.support.web.interceptor.model.URITopLevelVO;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.ModelAndView;

import java.util.Collections;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
@Slf4j
public class FrontURIInterceptor implements HandlerInterceptor {

    private final URIService uriService;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
            throws Exception {
        String requestURI = request.getRequestURI();

        URICurrentMatching currentURI = uriService.getCurrentMatch(AppType.FRONT, requestURI);
        if (currentURI == null) {
            log.warn("매핑되지 않은 URI: {}", requestURI);
            // URI가 없어도 일단 계속 진행 (개발 중에는 에러 방지)
            // 운영 환경에서는 아래 주석을 해제하여 에러 처리
            // throw new RuntimeException("매핑되지 않은 URI: " + requestURI);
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
            log.debug("POST_HANDLE_END::modelAndView is null");
            return;
        }

        if (!isAjaxRequest(request)) {
            try {
                GetTopLevelUri topTierOutput = uriService.getTopLevelUri(AppType.FRONT);
                modelAndView.addObject("topNode", recursiveMapping(topTierOutput));

                if (modelAndView.getModelMap().getAttribute("currentURI") == null) {
                    modelAndView.addObject("currentURI", request.getAttribute("currentURI"));
                }

                modelAndView.addObject(
                        "menuHierarchy",
                        uriService.getUriAncestry(AppType.FRONT, request.getRequestURI()));
            } catch (Exception e) {
                log.warn("URI 정보 조회 실패: {}", e.getMessage());
            }
        }
    }

    private URITopLevelVO recursiveMapping(GetTopLevelUri output) {
        return new URITopLevelVO(
                output.getId(),
                output.getText(),
                output.getUri(),
                output.getShowOnNavi(),
                output.getChildren() != null
                        ? output.getChildren().stream()
                                .map(this::recursiveMapping)
                                .collect(Collectors.toList())
                        : Collections.emptyList());
    }

    private boolean isAjaxRequest(HttpServletRequest request) {
        return "XMLHttpRequest".equals(request.getHeader("X-Requested-With"));
    }
}
