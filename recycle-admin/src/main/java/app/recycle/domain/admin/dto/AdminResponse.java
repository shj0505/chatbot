package app.recycle.domain.admin.dto;

import app.recycle.domain.admin.Admin;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Getter
@Builder
public class AdminResponse {
    private String id;
    private String loginId;
    private String nickname;
    private String email;
    private LocalDateTime passwordUpdatedAt;
    private Boolean accountDisabled;
    private Integer loginFailCnt;
    private Boolean accountLocked;
    private List<String> roleIds;
    private LocalDateTime createdAt;
    private String createdBy;
    private LocalDateTime updatedAt;
    private String updatedBy;

    public static AdminResponse from(Admin admin) {
        List<String> roleIds = List.of();
        if (admin.getAdminRoles() != null) {
            roleIds = admin.getAdminRoles().stream()
                    .filter(ar -> ar.getRole() != null)
                    .map(ar -> ar.getRole().getId())
                    .collect(Collectors.toList());
        }

        return AdminResponse.builder()
                .id(admin.getId())
                .loginId(admin.getLoginId())
                .nickname(admin.getNickname())
                .email(admin.getEmail())
                .passwordUpdatedAt(admin.getPasswordUpdatedAt())
                .accountDisabled(admin.getAccountDisabled())
                .loginFailCnt(admin.getLoginFailCnt())
                .accountLocked(admin.getAccountLocked())
                .roleIds(roleIds)
                .createdAt(admin.getCreatedAt())
                .createdBy(admin.getCreatedBy())
                .updatedAt(admin.getUpdatedAt())
                .updatedBy(admin.getUpdatedBy())
                .build();
    }

    /**
     * 리스트 조회용 (roleIds 제외)
     */
    public static AdminResponse simpleFrom(Admin admin) {
        return AdminResponse.builder()
                .id(admin.getId())
                .loginId(admin.getLoginId())
                .nickname(admin.getNickname())
                .email(admin.getEmail())
                .passwordUpdatedAt(admin.getPasswordUpdatedAt())
                .accountDisabled(admin.getAccountDisabled())
                .loginFailCnt(admin.getLoginFailCnt())
                .accountLocked(admin.getAccountLocked())
                .createdAt(admin.getCreatedAt())
                .createdBy(admin.getCreatedBy())
                .updatedAt(admin.getUpdatedAt())
                .updatedBy(admin.getUpdatedBy())
                .build();
    }
}
