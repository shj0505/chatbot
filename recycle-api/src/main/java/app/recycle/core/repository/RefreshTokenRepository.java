package app.recycle.core.repository;

import app.recycle.core.entity.RefreshToken;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface RefreshTokenRepository extends JpaRepository<RefreshToken, String> {

    Optional<RefreshToken> findByToken(String token);

    Optional<RefreshToken> findByClientIdAndToken(String clientId, String token);

    List<RefreshToken> findByClientId(String clientId);

    @Modifying
    @Query("DELETE FROM RefreshToken t WHERE t.clientId = :clientId")
    void deleteByClientId(String clientId);

    @Modifying
    @Query("DELETE FROM RefreshToken t WHERE t.expiresAt < :now")
    int deleteExpiredTokens(LocalDateTime now);

    boolean existsByToken(String token);
}
