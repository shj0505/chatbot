package app.recycle.domain.user.dto;

import app.recycle.domain.user.User;
import app.recycle.domain.user.SignUpType;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Getter
@Builder
public class UserResponse {
    private String id;
    private String email;
    private String nickname;
    private SignUpType signUpType;
    private LocalDateTime passwordUpdatedAt;
    private Boolean accountDisabled;
    private Integer loginFailCnt;
    private Boolean accountLocked;
    private List<String> roleIds;
    private LocalDateTime createdAt;
    private String createdBy;
    private LocalDateTime updatedAt;
    private String updatedBy;

    public static UserResponse from(User user) {
        List<String> roleIds = List.of();
        if (user.getUserRoles() != null) {
            roleIds = user.getUserRoles().stream()
                    .filter(ur -> ur.getRole() != null)
                    .map(ur -> ur.getRole().getId())
                    .collect(Collectors.toList());
        }

        return UserResponse.builder()
                .id(user.getId())
                .email(user.getEmail())
                .nickname(user.getNickname())
                .signUpType(user.getSignUpType())
                .passwordUpdatedAt(user.getPasswordUpdatedAt())
                .accountDisabled(user.getAccountDisabled())
                .loginFailCnt(user.getLoginFailCnt())
                .accountLocked(user.getAccountLocked())
                .roleIds(roleIds)
                .createdAt(user.getCreatedAt())
                .createdBy(user.getCreatedBy())
                .updatedAt(user.getUpdatedAt())
                .updatedBy(user.getUpdatedBy())
                .build();
    }
}
