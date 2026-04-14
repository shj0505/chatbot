package app.recycle.support.security;

import lombok.Getter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.User;

import java.util.Collection;

@Getter
public class AdminUser extends User {

    private final String id;
    private final String nickname;
    private final boolean accountLocked;
    private final int loginFailCount;
    private final long remainPasswordDays;

    public AdminUser(
            String id,
            String username,
            String password,
            String nickname,
            boolean enabled,
            boolean accountNonExpired,
            boolean credentialsNonExpired,
            boolean accountNonLocked,
            int loginFailCount,
            long remainPasswordDays,
            Collection<? extends GrantedAuthority> authorities) {
        super(username, password, enabled, accountNonExpired, credentialsNonExpired, accountNonLocked, authorities);
        this.id = id;
        this.nickname = nickname;
        this.accountLocked = !accountNonLocked;
        this.loginFailCount = loginFailCount;
        this.remainPasswordDays = remainPasswordDays;
    }
}
