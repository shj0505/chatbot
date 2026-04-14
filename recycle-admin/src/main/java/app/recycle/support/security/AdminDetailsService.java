package app.recycle.support.security;

import app.recycle.domain.admin.Admin;
import app.recycle.domain.admin.AdminRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AdminDetailsService implements UserDetailsService {

    private final AdminRepository adminRepository;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        Admin admin = adminRepository.findByLoginId(username)
                .orElseThrow(() -> new UsernameNotFoundException("사용자를 찾을 수 없습니다: " + username));

        List<SimpleGrantedAuthority> authorities = admin.getAdminRoles().stream()
                .map(adminRole -> new SimpleGrantedAuthority("ROLE_" + adminRole.getRole().getName()))
                .collect(Collectors.toList());

        long remainPasswordDays = calculateRemainPasswordDays(admin.getPasswordChangedAt());

        return new AdminUser(
                admin.getId(),
                admin.getLoginId(),
                admin.getPassword(),
                admin.getNickname(),
                true,
                true,
                true,
                !admin.getAccountLock(),
                admin.getLoginFailCount() != null ? admin.getLoginFailCount() : 0,
                remainPasswordDays,
                authorities
        );
    }

    private long calculateRemainPasswordDays(LocalDate passwordChangedAt) {
        if (passwordChangedAt == null) {
            return 0;
        }
        LocalDate expiryDate = passwordChangedAt.plusDays(90);
        return ChronoUnit.DAYS.between(LocalDate.now(), expiryDate);
    }
}
