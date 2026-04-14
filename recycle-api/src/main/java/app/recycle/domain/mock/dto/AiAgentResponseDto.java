package app.recycle.domain.mock.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

/**
 * Mock AI Agent의 응답 규격 DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AiAgentResponseDto {
    private String sessionId;
    private String messageId;
    private String intentCode;
    private String actionType; // PASS_THROUGH(A), DATA_TRANSFORM(B), AUTO_EXECUTE(C), CONFIRM_EXECUTE(D)
    private Double confidence;
    private String message;
    private Map<String, Object> slots;
    private String confirmMessage;
    private ApiAction apiAction;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ApiAction {
        private String apiCode;
        private Map<String, Object> params;
    }
}
