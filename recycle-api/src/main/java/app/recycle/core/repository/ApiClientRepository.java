package app.recycle.core.repository;

import app.recycle.core.entity.ApiClient;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface ApiClientRepository extends JpaRepository<ApiClient, String>, JpaSpecificationExecutor<ApiClient> {

    Optional<ApiClient> findByClientId(String clientId);

    Optional<ApiClient> findByClientIdAndStatus(String clientId, String status);

    List<ApiClient> findByStatus(String status);

    boolean existsByClientId(String clientId);

    @Modifying
    @Query("UPDATE ApiClient c SET c.lastAccessAt = :accessAt WHERE c.clientId = :clientId")
    void updateLastAccessAt(String clientId, LocalDateTime accessAt);

    @Modifying
    @Query("UPDATE ApiClient c SET c.status = :status, c.updatedAt = CURRENT_TIMESTAMP WHERE c.id = :id")
    void updateStatus(String id, String status);
}
