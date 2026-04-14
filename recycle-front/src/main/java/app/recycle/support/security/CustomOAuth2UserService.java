package app.recycle.support.security;

import app.recycle.domain.role.Role;
import app.recycle.domain.role.RoleRepository;
import app.recycle.domain.user.User;
import app.recycle.domain.user.UserRepository;
import app.recycle.domain.user.UserRole;
import app.recycle.core.enums.SignUpType;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.client.userinfo.DefaultOAuth2UserService;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserRequest;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;

@Slf4j
@Service
@RequiredArgsConstructor
@ConditionalOnProperty(prefix = "spring.security.oauth2.client.registration.kakao", name = "client-id")
public class CustomOAuth2UserService extends DefaultOAuth2UserService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;

    @Override
    @Transactional
    public OAuth2User loadUser(OAuth2UserRequest userRequest) throws OAuth2AuthenticationException {
        OAuth2User oAuth2User = super.loadUser(userRequest);

        String registrationId = userRequest.getClientRegistration().getRegistrationId();
        Map<String, Object> attributes = oAuth2User.getAttributes();

        String socialId;
        String email;
        String nickname;

        switch (registrationId) {
            case "kakao":
                socialId = String.valueOf(attributes.get("id"));
                Map<String, Object> kakaoAccount = (Map<String, Object>) attributes.get("kakao_account");
                Map<String, Object> profile = (Map<String, Object>) kakaoAccount.get("profile");
                email = (String) kakaoAccount.get("email");
                nickname = (String) profile.get("nickname");
                break;
            case "naver":
                Map<String, Object> response = (Map<String, Object>) attributes.get("response");
                socialId = (String) response.get("id");
                email = (String) response.get("email");
                nickname = (String) response.get("nickname");
                break;
            case "google":
                socialId = (String) attributes.get("sub");
                email = (String) attributes.get("email");
                nickname = (String) attributes.get("name");
                break;
            default:
                throw new OAuth2AuthenticationException("지원하지 않는 소셜 로그인입니다: " + registrationId);
        }

        User user = userRepository.findBySocialId(socialId)
                .orElseGet(() -> createUser(socialId, email, nickname, registrationId));

        List<SimpleGrantedAuthority> authorities = user.getUserRoles().stream()
                .map(userRole -> new SimpleGrantedAuthority("ROLE_" + userRole.getRole().getId()))
                .toList();

        return new SocialUser(
                authorities,
                attributes,
                getNameAttributeKey(registrationId),
                user.getId(),
                "",
                true,
                true,
                true,
                true,
                user.getNickname(),
                0
        );
    }

    private User createUser(String socialId, String email, String nickname, String registrationId) {
        User user = new User();
        // id = 로그인 식별자: email 있으면 email, 없으면 socialId
        user.setId(email != null ? email : socialId);
        user.setSocialId(socialId);
        user.setEmail(email != null ? email : "");
        user.setNickname(nickname != null ? nickname : socialId);
        user.setSignUpType(getSignUpType(registrationId));
        user.setPasswordUpdatedAt(LocalDateTime.now());

        Role generalRole = roleRepository.findById("GENERAL")
                .orElseGet(() -> {
                    Role role = new Role("GENERAL");
                    role.setDescription("일반 사용자");
                    return roleRepository.save(role);
                });

        UserRole userRole = new UserRole();
        userRole.setId(UUID.randomUUID().toString());
        userRole.setUser(user);
        userRole.setRole(generalRole);

        user.setUserRoles(Set.of(userRole));

        return userRepository.save(user);
    }

    private SignUpType getSignUpType(String registrationId) {
        return switch (registrationId) {
            case "kakao" -> SignUpType.KAKAO;
            case "naver" -> SignUpType.NAVER;
            case "google" -> SignUpType.GOOGLE;
            default -> SignUpType.NORMAL;
        };
    }

    private String getNameAttributeKey(String registrationId) {
        return switch (registrationId) {
            case "kakao" -> "id";
            case "naver" -> "response";
            case "google" -> "sub";
            default -> "id";
        };
    }
}
