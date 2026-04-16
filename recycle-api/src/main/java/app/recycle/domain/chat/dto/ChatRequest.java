package app.recycle.domain.chat.dto;

import lombok.Data;

@Data
public class ChatRequest {
    private String sessionId;
    private String content;
    private String userId;  // nullable, 비로그인 시 null / POC: "mock_user_001"
}