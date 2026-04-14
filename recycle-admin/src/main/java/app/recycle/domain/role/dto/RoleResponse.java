package app.recycle.domain.role.dto;

import app.recycle.core.enums.AppType;
import app.recycle.domain.role.Role;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Getter
@Builder
public class RoleResponse {
    private String id;
    private String description;
    private Integer orderNo;
    private AppType appType;
    private List<String> privilegeIds;
    private LocalDateTime createdAt;
    private String createdBy;
    private LocalDateTime updatedAt;
    private String updatedBy;

    public static RoleResponse from(Role role) {
        List<String> privilegeIds = List.of();
        if (role.getRolePrivileges() != null) {
            privilegeIds = role.getRolePrivileges().stream()
                    .filter(rp -> rp.getPrivilege() != null)
                    .map(rp -> rp.getPrivilege().getId())
                    .collect(Collectors.toList());
        }

        return RoleResponse.builder()
                .id(role.getId())
                .description(role.getDescription())
                .orderNo(role.getOrderNo())
                .appType(role.getAppType())
                .privilegeIds(privilegeIds)
                .createdAt(role.getCreatedAt())
                .createdBy(role.getCreatedBy())
                .updatedAt(role.getUpdatedAt())
                .updatedBy(role.getUpdatedBy())
                .build();
    }

    /**
     * 리스트 조회용 (privilegeIds 제외)
     */
    public static RoleResponse simpleFrom(Role role) {
        return RoleResponse.builder()
                .id(role.getId())
                .description(role.getDescription())
                .orderNo(role.getOrderNo())
                .appType(role.getAppType())
                .createdAt(role.getCreatedAt())
                .createdBy(role.getCreatedBy())
                .updatedAt(role.getUpdatedAt())
                .updatedBy(role.getUpdatedBy())
                .build();
    }
}
