package app.recycle.core.service;

import app.recycle.core.entity.RefreshToken;
import app.recycle.core.entity.TokenBlacklist;
import app.recycle.core.repository.RefreshTokenRepository;
import app.recycle.core.repository.TokenBlacklistRepository;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jws;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.*;

@Slf4j
@Service
@Transactional(readOnly = true)
public class TokenService {

    private final RefreshTokenRepository refreshTokenRepository;
    private final TokenBlacklistRepository tokenBlacklistRepository;
    private final SecretKey secretKey;
    private final long accessTokenValidityMs;
    private final long refreshTokenValidityMs;

    public TokenService(
            RefreshTokenRepository refreshTokenRepository,
            TokenBlacklistRepository tokenBlacklistRepository,
            @Value("${jwt.secret}") String secret,
            @Value("${jwt.access-token-validity-seconds:3600}") long accessTokenValiditySeconds,
            @Value("${jwt.refresh-token-validity-seconds:604800}") long refreshTokenValiditySeconds) {
        this.refreshTokenRepository = refreshTokenRepository;
        this.tokenBlacklistRepository = tokenBlacklistRepository;
        this.secretKey = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        this.accessTokenValidityMs = accessTokenValiditySeconds * 1000;
        this.refreshTokenValidityMs = refreshTokenValiditySeconds * 1000;
    }

    /**
     * Access Token + Refresh Token 쌍 생성
     */
    @Transactional
    public TokenPair createTokenPair(String clientId, List<String> roles, String clientIp, String userAgent) {
        Date now = new Date();

        // Access Token 생성
        String accessToken = Jwts.builder()
                .subject(clientId)
                .claim("roles", roles)
                .claim("type", "access")
                .issuedAt(now)
                .expiration(new Date(now.getTime() + accessTokenValidityMs))
                .signWith(secretKey)
                .compact();

        // Refresh Token 생성
        String refreshTokenValue = Jwts.builder()
                .subject(clientId)
                .claim("type", "refresh")
                .issuedAt(now)
                .expiration(new Date(now.getTime() + refreshTokenValidityMs))
                .signWith(secretKey)
                .compact();

        // Refresh Token DB 저장
        RefreshToken refreshToken = new RefreshToken();
        refreshToken.setId(UUID.randomUUID().toString());
        refreshToken.setClientId(clientId);
        refreshToken.setToken(refreshTokenValue);
        refreshToken.setExpiresAt(LocalDateTime.ofInstant(
                new Date(now.getTime() + refreshTokenValidityMs).toInstant(),
                ZoneId.systemDefault()));
        refreshToken.setClientIp(clientIp);
        refreshToken.setUserAgent(userAgent);
        refreshTokenRepository.save(refreshToken);

        return new TokenPair(accessToken, refreshTokenValue);
    }

    /**
     * Refresh Token으로 새 Access Token 발급
     */
    @Transactional
    public TokenPair refreshAccessToken(String refreshTokenValue, String clientIp, String userAgent) {
        // Refresh Token 검증
        if (!validateToken(refreshTokenValue)) {
            throw new IllegalArgumentException("유효하지 않은 Refresh Token입니다.");
        }

        // DB에서 Refresh Token 확인
        RefreshToken storedToken = refreshTokenRepository.findByToken(refreshTokenValue)
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 Refresh Token입니다."));

        if (storedToken.isExpired()) {
            refreshTokenRepository.delete(storedToken);
            throw new IllegalArgumentException("만료된 Refresh Token입니다.");
        }

        String clientId = getClientId(refreshTokenValue);
        List<String> roles = getRoles(refreshTokenValue);

        // 기존 Refresh Token 삭제
        refreshTokenRepository.delete(storedToken);

        // 새 토큰 쌍 발급
        return createTokenPair(clientId, roles, clientIp, userAgent);
    }

    /**
     * 토큰 검증
     */
    public boolean validateToken(String token) {
        try {
            // 블랙리스트 확인
            if (isBlacklisted(token)) {
                return false;
            }
            parseClaims(token);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * 토큰에서 Client ID 추출
     */
    public String getClientId(String token) {
        return parseClaims(token).getPayload().getSubject();
    }

    /**
     * 토큰에서 역할 목록 추출
     */
    @SuppressWarnings("unchecked")
    public List<String> getRoles(String token) {
        Claims claims = parseClaims(token).getPayload();
        Object roles = claims.get("roles");
        if (roles instanceof List) {
            return (List<String>) roles;
        }
        return Collections.emptyList();
    }

    /**
     * 로그아웃 (토큰 블랙리스트 등록)
     */
    @Transactional
    public void logout(String accessToken, String refreshToken, String clientId) {
        // Access Token 블랙리스트 등록
        if (accessToken != null && validateTokenWithoutBlacklistCheck(accessToken)) {
            blacklistToken(accessToken, clientId, "LOGOUT");
        }

        // Refresh Token 삭제
        if (refreshToken != null) {
            refreshTokenRepository.findByToken(refreshToken)
                    .ifPresent(refreshTokenRepository::delete);
        }

        // 해당 클라이언트의 모든 Refresh Token 삭제 (선택적)
        // refreshTokenRepository.deleteByClientId(clientId);
    }

    /**
     * 토큰 블랙리스트 등록
     */
    @Transactional
    public void blacklistToken(String token, String clientId, String reason) {
        try {
            String tokenHash = hashToken(token);
            Date expiration = parseClaims(token).getPayload().getExpiration();

            TokenBlacklist blacklist = new TokenBlacklist();
            blacklist.setId(UUID.randomUUID().toString());
            blacklist.setTokenHash(tokenHash);
            blacklist.setExpiresAt(LocalDateTime.ofInstant(expiration.toInstant(), ZoneId.systemDefault()));
            blacklist.setClientId(clientId);
            blacklist.setReason(reason);

            tokenBlacklistRepository.save(blacklist);
        } catch (Exception e) {
            log.error("Failed to blacklist token", e);
        }
    }

    /**
     * 토큰이 블랙리스트에 있는지 확인
     */
    public boolean isBlacklisted(String token) {
        try {
            String tokenHash = hashToken(token);
            return tokenBlacklistRepository.existsByTokenHash(tokenHash);
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * 만료된 토큰 정리 (스케줄러)
     */
    @Scheduled(cron = "0 0 * * * *") // 매시간
    @Transactional
    public void cleanupExpiredTokens() {
        LocalDateTime now = LocalDateTime.now();
        int deletedRefresh = refreshTokenRepository.deleteExpiredTokens(now);
        int deletedBlacklist = tokenBlacklistRepository.deleteExpiredTokens(now);
        log.info("Cleaned up expired tokens - Refresh: {}, Blacklist: {}", deletedRefresh, deletedBlacklist);
    }

    private Jws<Claims> parseClaims(String token) {
        return Jwts.parser().verifyWith(secretKey).build().parseSignedClaims(token);
    }

    private boolean validateTokenWithoutBlacklistCheck(String token) {
        try {
            parseClaims(token);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    private String hashToken(String token) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(token.getBytes(StandardCharsets.UTF_8));
            StringBuilder hexString = new StringBuilder();
            for (byte b : hash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) hexString.append('0');
                hexString.append(hex);
            }
            return hexString.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("SHA-256 algorithm not found", e);
        }
    }

    @Getter
    public static class TokenPair {
        private final String accessToken;
        private final String refreshToken;

        public TokenPair(String accessToken, String refreshToken) {
            this.accessToken = accessToken;
            this.refreshToken = refreshToken;
        }
    }
}
