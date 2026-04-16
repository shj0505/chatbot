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
    private final LocalDateTime createdAt;

    private ChatMessageResponse(ChatbotMessage msg, java.util.Map<String, Object> apiResponse) {
        this.messageId = msg.getMessageId();
        this.role = msg.getRole();
        this.content = msg.getContent();
        this.actionType = msg.getActionType();
        this.intentCode = msg.getIntentCode();
        this.slots = msg.getSlots();
        this.apiResponse = apiResponse;
        this.confirmMessage = msg.getConfirmMessage();
        this.createdAt = msg.getCreatedAt();
    }

    public static ChatMessageResponse from(ChatbotMessage msg) {
        return new ChatMessageResponse(msg, null);
    }

    public static ChatMessageResponse from(ChatbotMessage msg, java.util.Map<String, Object> apiResponse) {
        return new ChatMessageResponse(msg, apiResponse);
    }
}
