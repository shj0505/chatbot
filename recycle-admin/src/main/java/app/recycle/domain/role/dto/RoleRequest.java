package app.recycle.domain.role.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.Min;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
public class RoleRequest {

    @NotBlank(message = "역할 ID는 필수입니다")
    @Size(min = 2, max = 50, message = "역할 ID는 2~50자여야 합니다")
    @Pattern(regexp = "^[A-Z][A-Z0-9_]*$", message = "역할 ID는 대문자로 시작하고, 대문자/숫자/언더스코어만 허용됩니다")
    private String id;

    @Size(max = 200, message = "설명은 200자 이내여야 합니다")
    private String description;

    @Min(value = 0, message = "정렬 순서는 0 이상이어야 합니다")
    private Integer orderNo;

    private List<String> privilegeIds;
}
