package app.recycle.domain.chatbot.stats.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class HourlySessionDto {
    private int hour;
    private long count;
}
