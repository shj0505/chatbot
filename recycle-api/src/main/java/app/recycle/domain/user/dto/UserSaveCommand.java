package app.recycle.domain.user.dto;

import app.recycle.domain.user.SignUpType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.List;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserSaveCommand {
    private String id;
    private String password;
    private String email;
    private String nickname;
    private SignUpType signUpType;
    private Boolean accountDisabled;
    private Boolean accountLocked;
    private List<String> roleIds;
}
