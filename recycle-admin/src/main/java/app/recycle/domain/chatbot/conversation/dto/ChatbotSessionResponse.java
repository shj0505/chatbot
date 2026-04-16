package app.recycle.domain.chatbot.conversation.dto;

import app.recycle.domain.chatbotsession.ChatbotSession;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Getter
@NoArgsConstructor
public class ChatbotSessionResponse {

    private String sessionId;
    private String userId;
    private LocalDateTime lastMessageAt;
    private String status;
    private LocalDateTime createdAt;

    public ChatbotSessionResponse(ChatbotSession s) {
        this.sessionId = s.getSessionId();
        this.userId = s.getUserId();
        this.lastMessageAt = s.getLastMessageAt();
        this.status = s.getStatus();
        this.createdAt = s.getCreatedAt();
    }
}
