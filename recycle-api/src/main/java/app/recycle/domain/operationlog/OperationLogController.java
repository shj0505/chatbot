package app.recycle.domain.operationlog;

import app.recycle.core.enums.AppType;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.Builder;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/v1/operation-logs")
@RequiredArgsConstructor
@Tag(name = "OperationLog", description = "운영 로그 API")
public class OperationLogController {

    private final OperationLogService operationLogService;

    @GetMapping
    @Operation(summary = "운영 로그 목록 조회", description = "운영 로그 목록을 페이징하여 조회합니다")
    public ResponseEntity<Page<OperationLogResponse>> list(@PageableDefault(size = 20) Pageable pageable) {
        Page<OperationLogResponse> response = operationLogService.getLogs(null, pageable)
                .map(OperationLogResponse::from);
        return ResponseEntity.ok(response);
    }

    @Getter
    @Builder
    public static class OperationLogResponse {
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
}
