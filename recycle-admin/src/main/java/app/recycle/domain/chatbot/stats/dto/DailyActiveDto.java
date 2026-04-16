package app.recycle.domain.chatbot.stats.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class DailyActiveDto {
    private String date;
    private long count;
}
