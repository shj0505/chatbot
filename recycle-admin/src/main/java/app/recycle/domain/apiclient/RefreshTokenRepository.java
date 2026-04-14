package app.recycle.domain.apiclient;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Optional;

@Repository
public interface RefreshTokenRepository extends JpaRepository<RefreshToken, String> {

    Optional<RefreshToken> findByToken(String token);

    Page<RefreshToken> findByClientId(String clientId, Pageable pageable);

    long countByClientId(String clientId);

    @Modifying
    @Query("DELETE FROM RefreshToken r WHERE r.clientId = :clientId")
    int deleteByClientId(String clientId);

    @Modifying
    @Query("DELETE FROM RefreshToken r WHERE r.expiresAt < :now")
    int deleteExpiredTokens(LocalDateTime now);
}
