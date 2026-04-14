package app.recycle.domain.admin.dto;

import jakarta.validation.constraints.NotEmpty;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
public class RemoveAdminRequest {

    @NotEmpty(message = "삭제할 관리자 ID가 필요합니다")
    private List<String> ids;
}
