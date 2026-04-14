package app.recycle.domain.apiclient;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Optional;

@Repository
public interface ApiClientRepository extends JpaRepository<ApiClient, String>, JpaSpecificationExecutor<ApiClient> {

    Optional<ApiClient> findByClientId(String clientId);

    Optional<ApiClient> findByClientIdAndStatus(String clientId, String status);

    boolean existsByClientId(String clientId);

    Page<ApiClient> findByStatus(String status, Pageable pageable);

    Page<ApiClient> findByNameContainingOrClientIdContaining(String name, String clientId, Pageable pageable);

    @Modifying
    @Query("UPDATE ApiClient a SET a.lastAccessAt = :lastAccessAt WHERE a.clientId = :clientId")
    void updateLastAccessAt(String clientId, LocalDateTime lastAccessAt);

    @Modifying
    @Query("UPDATE ApiClient a SET a.status = :status, a.updatedAt = CURRENT_TIMESTAMP WHERE a.id = :id")
    void updateStatus(String id, String status);

    @Modifying
    @Query("UPDATE ApiClient a SET a.clientSecret = :clientSecret, a.updatedAt = CURRENT_TIMESTAMP WHERE a.id = :id")
    void updateClientSecret(String id, String clientSecret);
}
