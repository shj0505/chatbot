package app.recycle.domain.chatbot.stats;

import app.recycle.domain.chatbot.stats.dto.*;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDate;
import java.util.List;

@Mapper
public interface ChatbotStatsMapper {

    /** 오늘 기준 KPI (총 세션 수 / 평균 신뢰도 / 평균 응답시간) */
    KpiResponse selectKpi();

    /** 오늘 시간대별 세션 유입량 */
    List<HourlySessionDto> selectHourlySessions();

    /** 최근 오류 로그 N건 (status_code >= 400) */
    List<ErrorLogDto> selectRecentErrors(@Param("limit") int limit);

    /** 기간별 인텐트 호출 현황 */
    List<IntentStatDto> selectIntentStats(@Param("from") LocalDate from, @Param("to") LocalDate to);

    /** 기간별 Agent(api_code) 성공률 */
    List<AgentStatDto> selectAgentStats(@Param("from") LocalDate from, @Param("to") LocalDate to);

    /** 기간 내 고유 사용자 수 (MAU) */
    long selectMau(@Param("from") LocalDate from, @Param("to") LocalDate to);

    /** 기간 내 신규 사용자 수 (해당 기간이 첫 세션) */
    long selectNewUsers(@Param("from") LocalDate from, @Param("to") LocalDate to);

    /** 기간 내 총 세션 수 */
    long selectTotalSessions(@Param("from") LocalDate from, @Param("to") LocalDate to);

    /** 기간 내 일별 활성 사용자 수 */
    List<DailyActiveDto> selectDailyActiveUsers(@Param("from") LocalDate from, @Param("to") LocalDate to);
}
