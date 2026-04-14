package app.recycle.domain.user;

import app.recycle.domain.user.dto.UserSaveCommand;
import app.recycle.core.enums.SignUpType;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/v1/users")
@RequiredArgsConstructor
@Tag(name = "User", description = "사용자 관리 API")
public class UserController {

    private final UserService userService;

    @PostMapping
    @Operation(summary = "회원가입", description = "새로운 사용자를 등록합니다")
    public ResponseEntity<UserResponse> create(@Valid @RequestBody CreateUserRequest request) {
        User user = userService.save(request.toCommand());
        return ResponseEntity.ok(UserResponse.from(user));
    }

    @GetMapping("/{id}")
    @PreAuthorize("#id == authentication.name")
    @Operation(summary = "내 정보 조회", description = "본인의 사용자 정보를 조회합니다")
    public ResponseEntity<UserResponse> get(@PathVariable String id) {
        return userService.getUser(id)
                .map(user -> ResponseEntity.ok(UserResponse.from(user)))
                .orElse(ResponseEntity.notFound().build());
    }

    // 사용자 사이트에서는 사용자 목록 조회 비활성화
    // @GetMapping
    // @PreAuthorize("hasRole('ADMIN')")
    // @Operation(summary = "사용자 목록 조회", description = "사용자 목록을 페이징하여 조회합니다")
    // public ResponseEntity<Page<UserResponse>> list(@PageableDefault(size = 20) Pageable pageable) {
    //     Page<UserResponse> response = userService.getUsers(null, pageable)
    //             .map(UserResponse::from);
    //     return ResponseEntity.ok(response);
    // }

    @PutMapping("/{id}")
    @PreAuthorize("#id == authentication.name")
    @Operation(summary = "내 정보 수정", description = "본인의 사용자 정보를 수정합니다")
    public ResponseEntity<UserResponse> update(
            @PathVariable String id,
            @Valid @RequestBody UpdateUserRequest request) {
        User user = userService.save(request.toCommand(id));
        return ResponseEntity.ok(UserResponse.from(user));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("#id == authentication.name")
    @Operation(summary = "회원 탈퇴", description = "본인의 계정을 탈퇴합니다 (소프트 삭제)")
    public ResponseEntity<Void> remove(@PathVariable String id) {
        userService.remove(List.of(id));
        return ResponseEntity.noContent().build();
    }

    // Response DTO
    @Getter
    @Builder
    public static class UserResponse {
        private String id;
        private String email;
        private String nickname;
        private SignUpType signUpType;
        private LocalDateTime passwordUpdatedAt;
        private Boolean accountDisabled;
        private Integer loginFailCnt;
        private Boolean accountLocked;
        private LocalDateTime createdAt;
        private String createdBy;

        public static UserResponse from(User user) {
            return UserResponse.builder()
                    .id(user.getId())
                    .email(user.getEmail())
                    .nickname(user.getNickname())
                    .signUpType(user.getSignUpType())
                    .passwordUpdatedAt(user.getPasswordUpdatedAt())
                    .accountDisabled(user.getAccountDisabled())
                    .loginFailCnt(user.getLoginFailCnt())
                    .accountLocked(user.getAccountLocked())
                    .createdAt(user.getCreatedAt())
                    .createdBy(user.getCreatedBy())
                    .build();
        }
    }

    // Request DTOs
    @Getter
    @Setter
    @NoArgsConstructor
    public static class CreateUserRequest {
        @NotBlank(message = "아이디는 필수입니다")
        private String id;
        @NotBlank(message = "비밀번호는 필수입니다")
        private String password;
        @NotBlank(message = "이메일은 필수입니다")
        @Email(message = "올바른 이메일 형식이 아닙니다")
        private String email;
        @NotBlank(message = "닉네임은 필수입니다")
        private String nickname;
        private SignUpType signUpType;
        private Boolean accountDisabled = false;
        private Boolean accountLocked = false;

        public UserSaveCommand toCommand() {
            return UserSaveCommand.builder()
                    .id(id)
                    .password(password)
                    .email(email)
                    .nickname(nickname)
                    .signUpType(signUpType)
                    .accountDisabled(accountDisabled)
                    .accountLocked(accountLocked)
                    .build();
        }
    }

    @Getter
    @Setter
    @NoArgsConstructor
    public static class UpdateUserRequest {
        private String password;
        @NotBlank(message = "이메일은 필수입니다")
        @Email(message = "올바른 이메일 형식이 아닙니다")
        private String email;
        @NotBlank(message = "닉네임은 필수입니다")
        private String nickname;
        private Boolean accountDisabled;
        private Boolean accountLocked;

        public UserSaveCommand toCommand(String id) {
            return UserSaveCommand.builder()
                    .id(id)
                    .password(password)
                    .email(email)
                    .nickname(nickname)
                    .accountDisabled(accountDisabled)
                    .accountLocked(accountLocked)
                    .build();
        }
    }

    @Getter
    @Setter
    @NoArgsConstructor
    public static class RemoveUserRequest {
        private List<String> ids;
    }
}
