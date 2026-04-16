package app.recycle.domain.mock;

import app.recycle.domain.mock.dto.AiAgentResponseDto;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

/**
 * Mock AI Agent Stub 컨트롤러
 * 사용자 입력 키워드에 따라 A/B/C/D 유형의 가짜 AI 응답을 반환합니다.
 */
@Slf4j
@RestController
@RequestMapping("/mock/agent")
@RequiredArgsConstructor
@Tag(name = "Mock AI Agent", description = "가짜 AI 에이전트 Stub")
public class MockAiAgentController {

    private final MockAgentService mockAgentService;

    @PostMapping("/chat")
    @Operation(summary = "Mock AI 대화", description = "키워드 기반으로 가짜 AI 응답을 반환합니다.")
    public AiAgentResponseDto chat(@RequestBody ChatRequest request) {
        return mockAgentService.processChat(request.getSessionId(), request.getContent());
    }

    @Data
    public static class ChatRequest {
        private String sessionId;
        private String content;
    }
}
