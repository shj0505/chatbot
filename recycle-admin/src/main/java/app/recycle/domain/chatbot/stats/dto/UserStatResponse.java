package app.recycle.domain.chatbot.stats.dto;

import java.util.List;

public record UserStatResponse(
        long mau,
        long newUsers,
        long totalSessions,
        double avgSessions,
        List<DailyActiveDto> daily
) {}
