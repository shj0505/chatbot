package app.recycle.domain.chatbot.scenario.dto;

import app.recycle.domain.chatbotscenario.ChatbotScenario;

import java.time.LocalDateTime;

public record ChatbotScenarioResponse(
        Long id,
        String scenarioKey,
        String category,
        String type,
        String content,
        String status,
        LocalDateTime updatedAt
) {
    public ChatbotScenarioResponse(ChatbotScenario s) {
        this(s.getId(), s.getScenarioKey(), s.getCategory(), s.getType(),
                s.getContent(), s.getStatus(), s.getUpdatedAt());
    }
}
