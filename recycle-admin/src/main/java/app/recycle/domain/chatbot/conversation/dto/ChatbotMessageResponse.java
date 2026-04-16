package app.recycle.domain.chatbot.conversation.dto;

import app.recycle.domain.chatbotactionlog.ChatbotActionLog;
import app.recycle.domain.chatbotmessage.ChatbotMessage;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.Map;

@Getter
@NoArgsConstructor
public class ChatbotMessageResponse {

    private Long id;
    private String messageId;
    private String role;
    private String content;
    private String intentCode;
    private String actionType;
    private String responseStatus;
    private Float confidence;
    private LocalDateTime createdAt;
    private Map<String, Object> apiResponse; // DATA_TRANSFORM/AUTO_EXECUTE API 응답 데이터

    public ChatbotMessageResponse(ChatbotMessage m, ChatbotActionLog log) {
        this.id = m.getId();
        this.messageId = m.getMessageId();
        this.role = m.getRole();
        this.content = m.getContent();
        this.intentCode = m.getIntentCode();
        this.actionType = m.getActionType();
        this.responseStatus = m.getResponseStatus();
        this.confidence = m.getConfidence();
        this.createdAt = m.getCreatedAt();
        if (log != null) {
            this.apiResponse = log.getResponseData();
        }
    }
}