package app.recycle.support.security;

import app.recycle.core.enums.AppType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface LoggedInUserRepository extends JpaRepository<LoggedInUser, String> {

    Optional<LoggedInUser> findByAppTypeAndLoginId(AppType appType, String loginId);

    void deleteByAppTypeAndLoginId(AppType appType, String loginId);
}
