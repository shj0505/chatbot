package app.recycle.domain.privilege.dto;

import app.recycle.domain.privilege.Privilege;
import app.recycle.core.enums.AppType;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@Builder
public class PrivilegeResponse {
    private String id;
    private String description;
    private Integer orderNo;
    private AppType appType;
    private LocalDateTime createdAt;
    private String createdBy;
    private LocalDateTime updatedAt;
    private String updatedBy;

    public static PrivilegeResponse from(Privilege privilege) {
        return PrivilegeResponse.builder()
                .id(privilege.getId())
                .description(privilege.getDescription())
                .orderNo(privilege.getOrderNo())
                .appType(privilege.getAppType())
                .createdAt(privilege.getCreatedAt())
                .createdBy(privilege.getCreatedBy())
                .updatedAt(privilege.getUpdatedAt())
                .updatedBy(privilege.getUpdatedBy())
                .build();
    }
}
