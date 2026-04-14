package app.recycle.domain.uicode.dto;

import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class UICodeRequest {

    @NotBlank(message = "코드 ID는 필수입니다")
    @Size(min = 1, max = 100, message = "코드 ID는 1~100자여야 합니다")
    private String id;

    @Size(max = 100, message = "상위 코드 ID는 100자 이내여야 합니다")
    private String parentId;

    @Min(value = 0, message = "정렬 순서는 0 이상이어야 합니다")
    private Integer orderNo;

    @NotBlank(message = "코드명은 필수입니다")
    @Size(max = 200, message = "코드명은 200자 이내여야 합니다")
    private String codeText;

    @Size(max = 200, message = "코드값은 200자 이내여야 합니다")
    private String codeValue;

    @Size(max = 100, message = "메시지 코드는 100자 이내여야 합니다")
    private String msgCode;

    private Boolean inUse = true;
}
