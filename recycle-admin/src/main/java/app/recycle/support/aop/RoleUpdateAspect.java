package app.recycle.support.aop;

import app.recycle.domain.admin.Admin;
import app.recycle.domain.admin.AdminRepository;
import app.recycle.domain.admin.dto.AdminSaveCommand;
import app.recycle.domain.operationlog.OperationLogService;
import app.recycle.domain.operationlog.OperationLogType;
import app.recycle.core.enums.AppType;
import app.recycle.core.util.CommonUtil;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Aspect
@Component
@RequiredArgsConstructor
@Slf4j
public class RoleUpdateAspect {

    private final AdminRepository adminRepository;
    private final OperationLogService operationLogService;

    @Around("execution(* app.recycle.domain.admin.AdminService.save(..))")
    public Object logRoleUpdate(ProceedingJoinPoint joinPoint) throws Throwable {
        Object[] args = joinPoint.getArgs();

        if (args.length == 0 || !(args[0] instanceof AdminSaveCommand)) {
            return joinPoint.proceed();
        }

        AdminSaveCommand command = (AdminSaveCommand) args[0];
        String adminId = StringUtils.hasText(command.getId()) ? command.getId() : command.getLoginId();
        List<String> newRoleIds = command.getRoleIds() != null ? command.getRoleIds() : Collections.emptyList();

        // 기존 역할 조회
        final List<String> beforeRoles;
        Optional<Admin> existingAdmin = adminRepository.findById(adminId);
        if (existingAdmin.isPresent()) {
            Admin admin = existingAdmin.get();
            if (admin.getAdminRoles() != null) {
                beforeRoles = admin.getAdminRoles().stream()
                        .filter(ar -> ar.getRole() != null)
                        .map(ar -> ar.getRole().getId())
                        .collect(Collectors.toList());
            } else {
                beforeRoles = Collections.emptyList();
            }
        } else {
            beforeRoles = Collections.emptyList();
        }

        // 원래 메서드 실행
        Object result = joinPoint.proceed();

        // 역할 변경 여부 확인
        boolean rolesChanged = false;
        if (beforeRoles.size() != newRoleIds.size()) {
            rolesChanged = true;
        } else if (!beforeRoles.isEmpty() || !newRoleIds.isEmpty()) {
            rolesChanged = newRoleIds.stream().anyMatch(roleId -> !beforeRoles.contains(roleId));
        }

        // 역할이 변경된 경우 로그 기록
        if (rolesChanged) {
            String operatorId = Optional.ofNullable(CommonUtil.getLoginUsername()).orElse("SYSTEM");
            HttpServletRequest request = CommonUtil.getRequest();

            String taskDesc = String.format(
                    "`%s` grants [%s] permissions to `%s`",
                    operatorId,
                    String.join(", ", newRoleIds),
                    adminId
            );

            operationLogService.save(
                    AppType.ADMIN,
                    OperationLogType.ROLE_UPDATE,
                    adminId,
                    request != null ? CommonUtil.getClientIP(request) : null,
                    taskDesc
            );

            log.info("Role update logged: {}", taskDesc);
        }

        return result;
    }
}
