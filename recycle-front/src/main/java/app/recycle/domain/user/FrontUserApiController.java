package app.recycle.domain.user;

import app.recycle.domain.user.dto.UserSaveCommand;
import app.recycle.core.enums.SignUpType;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/**
 * Front 사용자 API Controller
 * - /api/public/** : 비로그인 사용자 접근 가능 (회원가입 등)
 * - /api/front/** : 로그인 사용자만 접근 가능
 */
@RestController
@RequiredArgsConstructor
@Tag(name = "Front User API", description = "프론트 사용자 API")
public class FrontUserApiController {

    private final UserService userService;

    /**
     * 회원가입 (Public)
     */
    @PostMapping("/api/public/user/create")
    @Operation(summary = "회원가입", description = "새로운 사용자를 등록합니다")
    public ResponseEntity<UserResponse> create(@Valid @RequestBody CreateUserRequest request) {
        User user = userService.save(request.toCommand());
        return ResponseEntity.ok(UserResponse.from(user));
    }

    /**
     * 내 정보 수정 (Front - 로그인 필요)
     */
    @PutMapping("/api/front/user/update")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "내 정보 수정", description = "본인의 사용자 정보를 수정합니다")
    public ResponseEntity<UserResponse> update(@Valid @RequestBody UpdateUserRequest request,
                                               @RequestParam String id) {
        User user = userService.save(request.toCommand(id));
        return ResponseEntity.ok(UserResponse.from(user));
    }

    // Response DTO
    @Getter
    public static class UserResponse {
        private String id;
        private String email;
        private String nickname;

        public static UserResponse from(User user) {
            UserResponse response = new UserResponse();
            response.id = user.getId();
            response.email = user.getEmail();
            response.nickname = user.getNickname();
            return response;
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
        private String passwordRe;
        @NotBlank(message = "이메일은 필수입니다")
        @Email(message = "올바른 이메일 형식이 아닙니다")
        private String email;
        @NotBlank(message = "닉네임은 필수입니다")
        private String nickname;

        public UserSaveCommand toCommand() {
            return UserSaveCommand.builder()
                    .id(id)
                    .password(password)
                    .email(email)
                    .nickname(nickname)
                    .signUpType(SignUpType.NORMAL)
                    .accountDisabled(false)
                    .accountLocked(false)
                    .build();
        }
    }

    @Getter
    @Setter
    @NoArgsConstructor
    public static class UpdateUserRequest {
        private String password;
        private String passwordRe;
        @NotBlank(message = "이메일은 필수입니다")
        @Email(message = "올바른 이메일 형식이 아닙니다")
        private String email;
        @NotBlank(message = "닉네임은 필수입니다")
        private String nickname;
        private Long fileMappingId;

        public UserSaveCommand toCommand(String id) {
            return UserSaveCommand.builder()
                    .id(id)
                    .password(password)
                    .email(email)
                    .nickname(nickname)
                    .fileMappingId(fileMappingId)
                    .build();
        }
    }
}
