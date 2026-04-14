package app.recycle.domain.operationlog;

import app.recycle.core.enums.AppType;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class OperationLogService {

    private final OperationLogRepository operationLogRepository;

    public Optional<OperationLog> getLog(String id) {
        return operationLogRepository.findById(id);
    }

    public Page<OperationLog> getLogs(Pageable pageable) {
        return operationLogRepository.findAll(pageable);
    }

    public Page<OperationLog> getLogs(Specification<OperationLog> spec, Pageable pageable) {
        return operationLogRepository.findAll(spec, pageable);
    }

    @Transactional
    public OperationLog save(AppType appType, OperationLogType logType, String targetId, String ip, String taskDesc) {
        OperationLog log = new OperationLog(
                UUID.randomUUID().toString(),
                appType,
                logType,
                targetId,
                ip,
                taskDesc
        );
        return operationLogRepository.save(log);
    }
}
