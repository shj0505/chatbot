package app.recycle.domain.chatbot.scenario.dto;

import jakarta.validation.constraints.NotBlank;

public record ChatbotScenarioUpdateRequest(
        @NotBlank String content,
        String status
) {}
