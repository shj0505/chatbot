package app.recycle.domain.apiclient.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class ApiClientRequest {

    private String id;

    @NotBlank(message = "Client ID는 필수입니다.")
    @Size(min = 3, max = 50, message = "Client ID는 3~50자 사이여야 합니다.")
    @Pattern(regexp = "^[a-zA-Z0-9_-]+$", message = "Client ID는 영문, 숫자, 하이픈, 언더스코어만 사용 가능합니다.")
    private String clientId;

    @NotBlank(message = "이름은 필수입니다.")
    @Size(max = 100, message = "이름은 100자 이내여야 합니다.")
    private String name;

    @Size(max = 500, message = "설명은 500자 이내여야 합니다.")
    private String description;

    @Size(max = 500, message = "역할은 500자 이내여야 합니다.")
    private String roles;

    @Size(max = 500, message = "허용 IP는 500자 이내여야 합니다.")
    private String allowedIps;

    private Integer dailyRateLimit;

    private Integer minuteRateLimit;
}
