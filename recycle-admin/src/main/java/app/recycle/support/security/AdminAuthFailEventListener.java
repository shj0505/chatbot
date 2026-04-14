package app.recycle.support.security;

import app.recycle.core.enums.AppType;
import app.recycle.core.util.CommonUtil;
import app.recycle.domain.admin.Admin;
import app.recycle.domain.admin.AdminRepository;
import app.recycle.domain.admin.AdminService;
import app.recycle.domain.operationlog.OperationLogService;
import app.recycle.domain.operationlog.OperationLogType;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.MessageSource;
import org.springframework.context.event.EventListener;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.event.AbstractAuthenticationFailureEvent;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.Optional;

@Component
@RequiredArgsConstructor
@Slf4j
public class AdminAuthFailEventListener {

    @Value("${app.admin.auth.fail.permit}")
    private int failPermit;

    private final AdminRepository adminRepository;
    private final AdminService adminService;
    private final OperationLogService operationLogService;
    private final MessageSource messageSource;

    @EventListener
    public void handleAuthenticationFailureEvent(AbstractAuthenticationFailureEvent event) {
        ServletRequestAttributes sra =
                (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        HttpServletRequest request = (sra != null) ? sra.getRequest() : null;
        String username = (String) event.getAuthentication().getPrincipal();

        if (event.getException() instanceof BadCredentialsException) {
            adminRepository.findByLoginId(username)
                    .filter(admin -> admin.getAccountLock() == null || !admin.getAccountLock())
                    .ifPresent(admin -> {
                        String adminId = admin.getId();
                        int failCnt = Optional.ofNullable(admin.getLoginFailCount()).orElse(0) + 1;
                        adminService.updateLoginFailCount(adminId, failCnt);

                        if (failCnt >= failPermit) {
                            // 계정 잠금 처리
                            adminService.updateAccountLock(adminId, true);

                            if (request != null) {
                                // 계정 잠금 메시지 전달
                                String lockMessage = getMessage("security.auth.fail.exceed", failPermit);
                                CommonUtil.addFlashAlertMessages(request.getSession(), lockMessage);

                                // 계정 잠금 로그 기록
                                operationLogService.save(
                                        AppType.ADMIN,
                                        OperationLogType.ACCOUNT_LOCKED,
                                        adminId,
                                        CommonUtil.getClientIP(request),
                                        getMessage("operate.account.locked", adminId)
                                );
                            }
                        }
                    });
        }
    }

    private String getMessage(String code, Object... args) {
        try {
            return messageSource.getMessage(code, args, LocaleContextHolder.getLocale());
        } catch (Exception e) {
            return code;
        }
    }
}
