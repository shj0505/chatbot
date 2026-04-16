package app.recycle.domain.chatbot.stats;

import app.recycle.domain.chatbot.stats.dto.*;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/admin/stats")
@RequiredArgsConstructor
public class ChatbotStatsApiController {

    private final ChatbotStatsMapper statsMapper;

    /** 실시간 KPI — 오늘 총 세션 / 평균 신뢰도 / 평균 응답시간 */
    @GetMapping("/kpi")
    public KpiResponse kpi() {
        return statsMapper.selectKpi();
    }

    /** 오늘 시간대별 세션 유입량 (바 차트용) */
    @GetMapping("/hourly")
    public List<HourlySessionDto> hourly() {
        return statsMapper.selectHourlySessions();
    }

    /** 최근 오류 로그 5건 (status_code >= 400) */
    @GetMapping("/errors")
    public List<ErrorLogDto> errors() {
        return statsMapper.selectRecentErrors(5);
    }

    /** 기간별 인텐트 호출 현황 */
    @GetMapping("/intents")
    public List<IntentStatDto> intents(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        return statsMapper.selectIntentStats(from, to);
    }

    /** 기간별 Agent 성공률 및 평균 소요시간 */
    @GetMapping("/agents")
    public List<AgentStatDto> agents(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        return statsMapper.selectAgentStats(from, to);
    }

    /** 기간별 이용고객 통계 (MAU / 신규 / 평균 세션) */
    @GetMapping("/users")
    public UserStatResponse users(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        long mau = statsMapper.selectMau(from, to);
        long newUsers = statsMapper.selectNewUsers(from, to);
        long totalSessions = statsMapper.selectTotalSessions(from, to);
        double avgSessions = mau > 0 ? Math.round((double) totalSessions / mau * 10.0) / 10.0 : 0.0;
        List<DailyActiveDto> daily = statsMapper.selectDailyActiveUsers(from, to);
        return new UserStatResponse(mau, newUsers, totalSessions, avgSessions, daily);
    }
}
