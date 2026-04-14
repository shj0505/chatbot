package app.recycle.domain.uri;

import app.recycle.core.enums.AppType;
import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
public class UriRequest {

    @Size(max = 100, message = "ID는 100자 이내여야 합니다")
    private String id;

    @NotNull(message = "앱 타입은 필수입니다")
    private AppType appType;

    @Size(max = 100, message = "상위 코드 ID는 100자 이내여야 합니다")
    private String parentId;

    @Min(value = 0, message = "정렬 순서는 0 이상이어야 합니다")
    private Integer orderNo;

    @NotBlank(message = "텍스트는 필수입니다")
    @Size(max = 200, message = "텍스트는 200자 이내여야 합니다")
    private String text;

    @Pattern(regexp = "^(/[a-zA-Z0-9_{}/-]*)*$|^$", message = "올바른 URI 형식이 아닙니다")
    @Size(max = 500, message = "URI는 500자 이내여야 합니다")
    private String uri;

    private Boolean showOnNavi = true;

    @Size(max = 200, message = "OG 제목은 200자 이내여야 합니다")
    private String ogTitle;

    @Size(max = 500, message = "OG 설명은 500자 이내여야 합니다")
    private String ogDesc;

    @Size(max = 500, message = "OG 키워드는 500자 이내여야 합니다")
    private String ogKeywords;

    @Size(max = 500, message = "OG 이미지 URL은 500자 이내여야 합니다")
    private String ogImage;

    @Size(max = 100, message = "스키마 타입은 100자 이내여야 합니다")
    private String schemaType;

    @Size(max = 5000, message = "스키마 데이터는 5000자 이내여야 합니다")
    private String schemaData;

    private List<String> roles;
}
