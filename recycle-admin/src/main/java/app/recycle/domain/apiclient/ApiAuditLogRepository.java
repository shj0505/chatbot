package app.recycle.domain.apiclient;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface ApiAuditLogRepository extends JpaRepository<ApiAuditLog, String>, JpaSpecificationExecutor<ApiAuditLog> {

    Page<ApiAuditLog> findByClientId(String clientId, Pageable pageable);

    Page<ApiAuditLog> findByCreatedAtBetween(LocalDateTime start, LocalDateTime end, Pageable pageable);

    List<ApiAuditLog> findByClientIdAndCreatedAtBetween(String clientId, LocalDateTime start, LocalDateTime end);

    @Query("SELECT COUNT(a) FROM ApiAuditLog a WHERE a.clientId = :clientId AND a.createdAt >= :since")
    long countByClientIdSince(String clientId, LocalDateTime since);

    @Query("SELECT COUNT(a) FROM ApiAuditLog a WHERE a.clientId = :clientId AND a.statusCode >= 400 AND a.createdAt >= :since")
    long countErrorsByClientIdSince(String clientId, LocalDateTime since);

    @Modifying
    @Query("DELETE FROM ApiAuditLog a WHERE a.createdAt < :before")
    int deleteOldLogs(LocalDateTime before);
}
