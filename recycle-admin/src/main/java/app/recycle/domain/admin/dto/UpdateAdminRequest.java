package app.recycle.domain.admin.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
public class UpdateAdminRequest {

    @NotBlank(message = "아이디는 필수입니다")
    private String id;

    private String password;

    private String nickname;

    @Email(message = "올바른 이메일 형식이 아닙니다")
    private String email;

    private Boolean accountDisabled;
    private Boolean accountLocked;
    private List<String> roleIds;

    public AdminSaveCommand toCommand() {
        return AdminSaveCommand.builder()
                .id(this.id)
                .password(this.password)
                .nickname(this.nickname)
                .email(this.email)
                .accountDisabled(this.accountDisabled)
                .accountLocked(this.accountLocked)
                .roleIds(this.roleIds)
                .build();
    }
}
