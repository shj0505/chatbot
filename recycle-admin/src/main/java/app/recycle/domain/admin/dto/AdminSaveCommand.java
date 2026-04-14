package app.recycle.domain.admin.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.List;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AdminSaveCommand {
    private String id;          // 수정 시 사용
    private String loginId;     // 로그인 아이디
    private String password;
    private String nickname;
    private String email;
    private Boolean accountDisabled;
    private Boolean accountLocked;
    private List<String> roleIds;
}
