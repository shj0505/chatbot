package app.recycle.support.security;

import app.recycle.core.enums.AppType;
import app.recycle.core.util.CommonUtil;
import app.recycle.domain.admin.AdminRepository;
import app.recycle.domain.admin.AdminService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.MessageSource;
import org.springframework.context.event.EventListener;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.security.authentication.event.AuthenticationSuccessEvent;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

@Component
@RequiredArgsConstructor
@Slf4j
public class AdminAuthSuccessEventListener {

    @Value("${app.admin.password.validity.period.days}")
    private long passwordValidPeriodDays;

    @Value("${app.admin.password.change.notice.period.days}")
    private long passwordChangeNoticeDays;

    private final AdminRepository adminRepository;
    private final AdminService adminService;
    private final LoggedInUserService loggedInUserService;
    private final MessageSource messageSource;

    @EventListener
    public void handleAuthenticationSuccessEvent(AuthenticationSuccessEvent event) {
        Authentication authentication = event.getAuthentication();
        AdminUser adminUser = (AdminUser) authentication.getPrincipal();

        HttpServletRequest request =
                ((ServletRequestAttributes) RequestContextHolder.getRequestAttributes()).getRequest();

        // 로그인 실패 횟수 초기화
        adminRepository.findByLoginId(authentication.getName())
                .ifPresent(admin -> adminService.updateLoginFailCount(admin.getId(), 0));

        // 패스워드 변경일 공지
        if (passwordValidPeriodDays != -1
                && adminUser.getRemainPasswordDays() <= passwordChangeNoticeDays) {
            String message = getMessage("security.password.change.notify", adminUser.getRemainPasswordDays());
            CommonUtil.addFlashAlertMessages(request.getSession(), message);
        }

        // 로그인 기록 생성
        loggedInUserService.save(
                AppType.ADMIN,
                authentication.getName(),
                CommonUtil.getClientIP(request)
        );
    }

    private String getMessage(String code, Object... args) {
        try {
            return messageSource.getMessage(code, args, LocaleContextHolder.getLocale());
        } catch (Exception e) {
            return code;
        }
    }
}
