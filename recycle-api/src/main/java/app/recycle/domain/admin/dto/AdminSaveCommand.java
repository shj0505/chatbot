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
    private String id;
    private String password;
    private String email;
    private Boolean accountDisabled;
    private Boolean accountLocked;
    private List<String> roleIds;
}
