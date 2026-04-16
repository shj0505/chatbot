package app.recycle.domain.chatbot.conversation.dto;

import app.recycle.domain.chatbotmessage.ChatbotMessage;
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
    /** 마지막 메시지 텍스트 (세션 목록 미리보기용) */
    private String lastMessage;
    /** 마지막 인텐트 코드 (세션 목록 칩 표시용) */
    private String lastIntent;

    public ChatbotSessionResponse(ChatbotSession s) {
        this.sessionId = s.getSessionId();
        this.userId = s.getUserId();
        this.lastMessageAt = s.getLastMessageAt();
        this.status = s.getStatus();
        this.createdAt = s.getCreatedAt();
    }

    public ChatbotSessionResponse(ChatbotSession s, ChatbotMessage lastMsg) {
        this(s);
        if (lastMsg != null) {
            this.lastMessage = lastMsg.getContent();
            this.lastIntent  = lastMsg.getIntentCode();
        }
    }
}
