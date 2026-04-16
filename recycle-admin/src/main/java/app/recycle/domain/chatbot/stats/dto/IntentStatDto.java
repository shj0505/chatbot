package app.recycle.domain.chatbot.stats.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class IntentStatDto {
    private String intentCode;
    private long count;
    private double ratio;
}
