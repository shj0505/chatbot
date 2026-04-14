package app.recycle.domain.operationlog.dto;

import app.recycle.core.enums.AppType;
import app.recycle.domain.operationlog.OperationLog;
import app.recycle.domain.operationlog.OperationLogType;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@Builder
public class OperationLogResponse {
    private String id;
    private AppType appType;
    private OperationLogType operationLogType;
    private String targetId;
    private String ip;
    private String taskDesc;
    private LocalDateTime createdAt;
    private String createdBy;

    public static OperationLogResponse from(OperationLog log) {
        return OperationLogResponse.builder()
                .id(log.getId())
                .appType(log.getAppType())
                .operationLogType(log.getOperationLogType())
                .targetId(log.getTargetId())
                .ip(log.getIp())
                .taskDesc(log.getTaskDesc())
                .createdAt(log.getCreatedAt())
                .createdBy(log.getCreatedBy())
                .build();
    }
}
