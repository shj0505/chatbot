package app.recycle.support.security;

import app.recycle.core.enums.AppType;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class LoggedInUserService {

    private final LoggedInUserRepository loggedInUserRepository;

    public Optional<LoggedInUser> findByAppTypeAndLoginId(AppType appType, String loginId) {
        return loggedInUserRepository.findByAppTypeAndLoginId(appType, loginId);
    }

    @Transactional
    public LoggedInUser save(AppType appType, String loginId, String clientIP) {
        LoggedInUser loggedInUser = loggedInUserRepository
                .findByAppTypeAndLoginId(appType, loginId)
                .orElse(new LoggedInUser());

        if (loggedInUser.getId() == null) {
            loggedInUser.setId(UUID.randomUUID().toString());
        }

        loggedInUser.setAppType(appType);
        loggedInUser.setLoginId(loginId);
        loggedInUser.setClientIP(clientIP);
        loggedInUser.setLastLoggedInAt(LocalDateTime.now());

        return loggedInUserRepository.save(loggedInUser);
    }

    @Transactional
    public void deleteByAppTypeAndLoginId(AppType appType, String loginId) {
        loggedInUserRepository.deleteByAppTypeAndLoginId(appType, loginId);
    }
}
