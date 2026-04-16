package app.recycle.domain.chatbot.stats.dto;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class ErrorLogDto {
    private String sessionId;
    private String apiCode;
    private String actionStep;
    private int statusCode;
    private int elapsedMs;
    private LocalDateTime createdAt;
}
