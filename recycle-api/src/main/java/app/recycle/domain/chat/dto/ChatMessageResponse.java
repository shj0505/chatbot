package app.recycle.domain.chat.dto;

import app.recycle.domain.chatbotmessage.ChatbotMessage;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
public class ChatMessageResponse {

    private final String messageId;
    private final String role;
    private final String content;
    private final String actionType;
    private final String intentCode;
    private final java.util.Map<String, Object> slots;
    private final java.util.Map<String, Object> apiResponse;
    private final String confirmMessage;
    private final boolean isExecuted;
    private final LocalDateTime createdAt;

    private ChatMessageResponse(ChatbotMessage msg, java.util.Map<String, Object> apiResponse, boolean isExecuted) {
        this.messageId = msg.getMessageId();
        this.role = msg.getRole();
        this.content = msg.getContent();
        this.actionType = msg.getActionType();
        this.intentCode = msg.getIntentCode();
        this.slots = msg.getSlots();
        this.apiResponse = apiResponse;
        this.confirmMessage = msg.getConfirmMessage();
        this.isExecuted = isExecuted;
        this.createdAt = msg.getCreatedAt();
    }

    public static ChatMessageResponse from(ChatbotMessage msg) {
        return new ChatMessageResponse(msg, null, false);
    }

    public static ChatMessageResponse from(ChatbotMessage msg, java.util.Map<String, Object> apiResponse) {
        return new ChatMessageResponse(msg, apiResponse, false);
    }

    public static ChatMessageResponse from(ChatbotMessage msg, java.util.Map<String, Object> apiResponse, boolean isExecuted) {
        return new ChatMessageResponse(msg, apiResponse, isExecuted);
    }
}
