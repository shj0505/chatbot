package app.recycle.domain.chatbot.scenario.dto;

import jakarta.validation.constraints.NotBlank;

public record ChatbotScenarioCreateRequest(
        @NotBlank String scenarioKey,
        @NotBlank String category,
        @NotBlank String type,
        @NotBlank String content
) {}
