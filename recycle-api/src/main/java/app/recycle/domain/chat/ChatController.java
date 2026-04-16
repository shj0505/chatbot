package app.recycle.domain.chat;

import app.recycle.domain.chat.dto.ChatRequest;
import app.recycle.domain.chat.dto.ChatMessageResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.http.codec.ServerSentEvent;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;

import java.util.List;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/api/chat")
@RequiredArgsConstructor
@Tag(name = "Chat", description = "챗봇 대화 API")
public class ChatController {

    private final ChatService chatService;

    /**
     * 사용자 메시지 → SSE 스트리밍 응답
     * - PASS_THROUGH: meta → token(×N) → done
     * - 그 외: meta → action → done
     */
    @PostMapping(value = "/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    @Operation(summary = "채팅 SSE 스트리밍", description = "사용자 메시지를 받아 SSE 방식으로 AI 응답을 스트리밍합니다.")
    public Flux<ServerSentEvent<String>> stream(@RequestBody ChatRequest request) {
        log.info("Chat stream request: session={}, content={}", request.getSessionId(), request.getContent());
        return chatService.streamChat(request);
    }

    /**
     * 인사말 및 하단 고정 문구 조회.
     * chat.html 진입 시 greeting.head(인사말)와 greeting.closing(하단 고정 멘트)를 함께 반환합니다.
     */
    @GetMapping("/greeting")
    @Operation(summary = "인사말 조회", description = "인사말(message)과 채팅창 하단 고정 멘트(closingMessage)를 반환합니다. sessionId를 전달하면 새 세션의 첫 메시지로 저장됩니다.")
    public Map<String, String> greeting(@RequestParam(required = false) String sessionId) {
        return chatService.getGreetingData(sessionId);
    }

    /**
     * 대화 종료 메시지 조회.
     * 종료 버튼 클릭 시 farewell.message 시나리오를 반환하고 세션을 EXPIRED 처리합니다.
     */
    @GetMapping("/farewell")
    @Operation(summary = "대화 종료 메시지 조회", description = "대화 종료 시 표시할 farewell 메시지를 반환합니다. sessionId를 전달하면 종료 메시지가 저장되고 세션이 EXPIRED 처리됩니다.")
    public Map<String, String> farewell(@RequestParam(required = false) String sessionId) {
        return chatService.getFarewellData(sessionId);
    }

    /**
     * 세션 대화 이력 조회.
     * 채팅 창 재진입 시 sessionId로 이전 대화 내역을 복원합니다.
     */
    @GetMapping("/session/{sessionId}/messages")
    @Operation(summary = "대화 이력 조회", description = "sessionId에 해당하는 대화 메시지 목록을 시간순으로 반환합니다.")
    public List<ChatMessageResponse> sessionMessages(@PathVariable String sessionId) {
        return chatService.getSessionMessages(sessionId);
    }

    /**
     * CONFIRM_EXECUTE 2단계 실행.
     * messageId만 전달하여 DB에 저장된 slots 기반으로 비즈니스 API를 호출합니다.
     * slots.targetDate가 null인 경우 FE Flatpickr 선택값(selectedDate)을 사용합니다.
     */
    @PostMapping("/action/confirm")
    @Operation(summary = "배송 변경 실행", description = "CONFIRM_EXECUTE 2단계: messageId 기반으로 배송 변경 API를 호출합니다.")
    public Map<String, Object> confirmAction(@RequestBody Map<String, String> request) {
        String messageId = request.get("messageId");
        String selectedDate = request.get("selectedDate");
        return chatService.executeConfirmAction(messageId, selectedDate);
    }
}
