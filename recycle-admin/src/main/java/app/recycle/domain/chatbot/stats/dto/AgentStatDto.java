package app.recycle.domain.chatbot.stats.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AgentStatDto {
    private String apiCode;
    private long total;
    private long success;
    private double successRate;
    private Double avgElapsedMs;
}
