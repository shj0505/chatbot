# Admin 상세 기능 — 02. 통계 대시보드

> **대상 화면:** `docs/ui/admin/stats.html`  
> **기능 개요:** 챗봇 시스템의 주요 성능 지표(KPI)와 서비스 사용량, 오류 로그 등을 한눈에 모니터링합니다.  
> **참고:** ERD 설계(v1.2) 및 `stats_dashboard_spec_v2.md`를 기반으로 하며, 데이터가 부재한 CSAT·상담사 이관 관련 지표는 제외합니다.

---

## 1. 실시간 모니터링 섹션 (오늘 기준)

### 1.1 핵심 KPI 카드
- **총 대화 세션:** 오늘 생성된 `chatbot_session` 수.
- **인텐트 인식률:** AI 응답 메시지(`chatbot_message`)의 `confidence` 평균값.
- **평균 응답 시간:** 오늘 발생한 외부 API 호출(`chatbot_action_log`)의 `elapsed_ms` 평균값.

### 1.2 시간대별 대화 현황
- 오늘 00:00부터 현재까지 시간당 세션 유입량을 바 차트로 표시.
- `chatbot_session.created_at` 기준 시간대별 집계.

### 1.3 시스템 오류 로그 (최근 5건)
- 외부 API 호출 실패 이력 표시.
- `chatbot_action_log` 중 `status_code` >= 400인 데이터를 최신순으로 정렬.

---

## 2. 기간별 분석 섹션 (날짜 필터 적용)

### 2.1 인텐트별 호출 현황
- 선택한 기간 내 가장 많이 호출된 인텐트 순위 테이블.
- `chatbot_message.intent_code` 기준 집계 및 비율 계산.

### 2.2 Agent 성공률 분석
- Agent별 외부 API 호출 성공률 및 평균 소요 시간 비교.
- `chatbot_action_log` 데이터를 `api_code`별로 그룹화하여 성공률(`status_code` < 400) 산출.

### 2.3 이용고객 통계
- **DAU/MAU:** 일간/월간 활성 사용자 수 (`user_id` 기준).
- **신규 고객:** 해당 기간 내 첫 세션을 생성한 사용자 수.
- **1인 평균 세션:** 전체 세션 수를 고유 사용자 수로 나눈 값.

---

## 3. 데이터 흐름

```
[화면 진입 / 새로고침]
  └─► GET /api/admin/stats/kpi         (실시간 지표)
  └─► GET /api/admin/stats/hourly      (시간대별 차트)
  └─► GET /api/admin/stats/errors      (오류 로그)

[날짜 필터 적용]
  └─► GET /api/admin/stats/intents?from=&to=
  └─► GET /api/admin/stats/agents?from=&to=
  └─► GET /api/admin/stats/users?from=&to=
```

---

## 4. 관련 DB 테이블

| 지표 그룹 | 주 사용 테이블 | 집계 기준 컬럼 |
|-----------|----------------|----------------|
| 세션/사용자 | `chatbot_session` | `session_id`, `user_id`, `created_at` |
| AI 품질/인텐트 | `chatbot_message` | `intent_code`, `confidence`, `created_at` |
| 시스템 성능/오류 | `chatbot_action_log` | `status_code`, `elapsed_ms`, `created_at` |

---

## 5. 관련 파일 목록

| 파일 | 역할 |
|------|------|
| `docs/ui/admin/stats.html` | UI 프로토타입 (수정본) |
| `recycle-admin/.../chatbot/stats/ChatbotStatsApiController.java` | 통계 API 컨트롤러 |
| `recycle-api/.../chatbotsession/ChatbotSessionRepository.java` | 통계용 쿼리 (JPQL/QueryDSL) |
