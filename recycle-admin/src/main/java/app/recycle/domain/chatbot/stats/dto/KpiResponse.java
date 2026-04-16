package app.recycle.domain.chatbot.stats.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class KpiResponse {
    private long totalSessions;
    private Double avgConfidence;
    private Double avgElapsedMs;
}
