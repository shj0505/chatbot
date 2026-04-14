package app.recycle.core.controller;

import app.recycle.core.service.ApiClientService;
import app.recycle.core.service.TokenService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Tag(name = "Authentication", description = "API 인증")
public class AuthController {

    private final ApiClientService apiClientService;
    private final TokenService tokenService;

    @PostMapping("/login")
    @Operation(summary = "로그인", description = "Client ID와 Secret으로 인증하여 토큰을 발급받습니다.")
    public ResponseEntity<TokenResponse> login(
            @Valid @RequestBody LoginRequest request,
            HttpServletRequest httpRequest) {

        // 자격 증명 검증
        if (!apiClientService.validateCredentials(request.getClientId(), request.getClientSecret())) {
            log.warn("Login failed for client: {}", request.getClientId());
            return ResponseEntity.status(401).body(
                    TokenResponse.error("인증에 실패했습니다. Client ID 또는 Secret을 확인하세요."));
        }

        // 클라이언트 정보 조회
        var client = apiClientService.findActiveClient(request.getClientId())
                .orElseThrow(() -> new IllegalArgumentException("활성화된 클라이언트가 아닙니다."));

        // 역할 목록 파싱
        List<String> roles = Arrays.asList(client.getRoles().split(","));

        // 토큰 발급
        String clientIp = getClientIp(httpRequest);
        String userAgent = httpRequest.getHeader("User-Agent");
        TokenService.TokenPair tokenPair = tokenService.createTokenPair(
                request.getClientId(), roles, clientIp, userAgent);

        // 마지막 접속 시간 업데이트
        apiClientService.updateLastAccess(request.getClientId());

        log.info("Login successful for client: {}", request.getClientId());

        return ResponseEntity.ok(TokenResponse.success(
                tokenPair.getAccessToken(),
                tokenPair.getRefreshToken()));
    }

    @PostMapping("/refresh")
    @Operation(summary = "토큰 갱신", description = "Refresh Token으로 새로운 Access Token을 발급받습니다.")
    public ResponseEntity<TokenResponse> refresh(
            @Valid @RequestBody RefreshRequest request,
            HttpServletRequest httpRequest) {

        try {
            String clientIp = getClientIp(httpRequest);
            String userAgent = httpRequest.getHeader("User-Agent");

            TokenService.TokenPair tokenPair = tokenService.refreshAccessToken(
                    request.getRefreshToken(), clientIp, userAgent);

            return ResponseEntity.ok(TokenResponse.success(
                    tokenPair.getAccessToken(),
                    tokenPair.getRefreshToken()));

        } catch (IllegalArgumentException e) {
            log.warn("Token refresh failed: {}", e.getMessage());
            return ResponseEntity.status(401).body(TokenResponse.error(e.getMessage()));
        }
    }

    @PostMapping("/logout")
    @Operation(summary = "로그아웃", description = "현재 토큰을 무효화합니다.")
    public ResponseEntity<LogoutResponse> logout(
            @RequestHeader(value = "Authorization", required = false) String authHeader,
            @RequestBody(required = false) LogoutRequest request) {

        String accessToken = null;
        String clientId = "UNKNOWN";

        // Authorization 헤더에서 Access Token 추출
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            accessToken = authHeader.substring(7);
        }

        // 현재 인증된 사용자 정보
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.isAuthenticated() && !"anonymousUser".equals(auth.getName())) {
            clientId = auth.getName();
        }

        // 로그아웃 처리
        String refreshToken = request != null ? request.getRefreshToken() : null;
        tokenService.logout(accessToken, refreshToken, clientId);

        log.info("Logout successful for client: {}", clientId);

        return ResponseEntity.ok(new LogoutResponse(true, "로그아웃되었습니다."));
    }

    private String getClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("WL-Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        if (ip != null && ip.contains(",")) {
            ip = ip.split(",")[0].trim();
        }
        return ip;
    }

    // DTO Classes
    @Data
    public static class LoginRequest {
        @NotBlank(message = "Client ID는 필수입니다.")
        private String clientId;

        @NotBlank(message = "Client Secret은 필수입니다.")
        private String clientSecret;
    }

    @Data
    public static class RefreshRequest {
        @NotBlank(message = "Refresh Token은 필수입니다.")
        private String refreshToken;
    }

    @Data
    public static class LogoutRequest {
        private String refreshToken;
    }

    @Data
    public static class TokenResponse {
        private boolean success;
        private String message;
        private String accessToken;
        private String refreshToken;
        private String tokenType = "Bearer";

        public static TokenResponse success(String accessToken, String refreshToken) {
            TokenResponse response = new TokenResponse();
            response.setSuccess(true);
            response.setMessage("인증에 성공했습니다.");
            response.setAccessToken(accessToken);
            response.setRefreshToken(refreshToken);
            return response;
        }

        public static TokenResponse error(String message) {
            TokenResponse response = new TokenResponse();
            response.setSuccess(false);
            response.setMessage(message);
            return response;
        }
    }

    @Data
    public static class LogoutResponse {
        private boolean success;
        private String message;

        public LogoutResponse(boolean success, String message) {
            this.success = success;
            this.message = message;
        }
    }
}
