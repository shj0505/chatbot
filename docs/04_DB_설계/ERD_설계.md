# 챗봇 시스템 DB 설계 보고서

본 문서는 **풀무원 디자인밀 AI 챗봇 POC**를 위한 데이터베이스 구조와 설계 전략을 정리한 문서입니다.

> **설계 기준**: `POC의뢰_내부RFP_v1.2.md`  
> **보조 참고**: `docs/02_인터페이스_및_명세/`, `docs/scenario/*.json` (누락 컬럼 보완 용도)  
> **DB**: MySQL 8.x | **ORM**: Spring Data JPA + QueryDSL + MyBatis

---

## 1. ERD 다이어그램 (Mermaid)

```mermaid
erDiagram

    CHATBOT_SESSION      ||--o{ CHATBOT_MESSAGE       : "보유"
    CHATBOT_SESSION      ||--o{ CHATBOT_ACTION_LOG    : "발생"
    CHATBOT_MESSAGE      ||--o{ CHATBOT_ACTION_LOG    : "트리거"
    CHATBOT_INTENT       ||--o{ CHATBOT_MESSAGE       : "분류"
    CHATBOT_INTENT       ||--o{ CHATBOT_ROUTING_RULE  : "정의"
    CHATBOT_INTENT       }o--|| CHATBOT_PROMPT_TEMPLATE : "참조"

    CHATBOT_SESSION {
        varchar50  session_id        PK  "세션 ID (sess_...)"
        varchar50  user_id               "사용자 고유 ID"
        datetime   created_at            "생성 일시"
        datetime   last_message_at       "최종 대화 일시"
        varchar10  status                "ACTIVE / EXPIRED"
        datetime   updated_at
        varchar50  updated_by
        boolean    is_deleted
        datetime   deleted_at
        varchar50  deleted_by
    }

    CHATBOT_MESSAGE {
        bigint     id               PK  "Auto Increment"
        varchar50  session_id       FK  "세션 ID"
        varchar50  message_id       UK  "메시지 고유 ID (msg_...)"
        varchar10  role                 "USER / ASSISTANT / SYSTEM"
        text       content              "메시지 본문"
        varchar50  intent_code      FK  "인텐트 코드 (SYSTEM 메시지는 nullable)"
        varchar20  action_type          "PASS_THROUGH / DATA_TRANSFORM / AUTO_EXECUTE / CONFIRM_EXECUTE"
        varchar10  response_status      "SUCCESS / ERROR / TIMEOUT"
        float      confidence           "AI 신뢰도 0~1"
        json       slots                "AI가 추출한 파라미터 (targetDate, deliveryType 등)"
        text       confirm_message      "D유형 확인 문구 (nullable)"
        datetime   created_at
        varchar50  created_by
        boolean    is_deleted
        datetime   deleted_at
        varchar50  deleted_by
    }

    CHATBOT_ACTION_LOG {
        bigint     id                    PK  "Auto Increment"
        varchar50  session_id            FK  "세션 ID"
        bigint     chatbot_message_id    FK  "트리거 메시지 ID"
        varchar50  api_code                  "호출 API 코드 (get_order_list 등)"
        varchar10  action_step               "CONFIRM / EXECUTE"
        json       request_data              "요청 파라미터"
        json       response_data             "응답 데이터"
        int        status_code               "HTTP 상태코드"
        int        elapsed_ms                "소요 시간(ms)"
        datetime   created_at
        varchar50  created_by
    }

    CHATBOT_INTENT {
        varchar50  intent_code      PK  "인텐트 코드 (ORDER_INQUIRY 등)"
        varchar100 intent_name          "인텐트명 (한글)"
        varchar20  action_type          "기본 분기 유형 (PASS_THROUGH / DATA_TRANSFORM / AUTO_EXECUTE / CONFIRM_EXECUTE)"
        bigint     template_id      FK  "전용 프롬프트 템플릿 ID (NULL=공통 프롬프트 사용)"
        boolean    use_yn               "사용 여부"
        boolean    is_deleted
        datetime   deleted_at
        varchar50  deleted_by
        datetime   created_at
        varchar50  created_by
        datetime   updated_at
        varchar50  updated_by
    }

    CHATBOT_ROUTING_RULE {
        bigint     id               PK  "Auto Increment"
        varchar50  intent_code      FK  "인텐트 코드"
        varchar50  agent_code           "AI Agent 코드"
        varchar200 agent_endpoint       "AI Agent 엔드포인트 (POC: MOCK URL, 운영: 실제 URL)"
        int        priority             "우선순위 (낮을수록 우선)"
        boolean    is_active            "활성화 여부"
        boolean    is_deleted
        datetime   deleted_at
        varchar50  deleted_by
        datetime   created_at
        varchar50  created_by
        datetime   updated_at
        varchar50  updated_by
    }

    CHATBOT_SCENARIO {
        bigint     id               PK  "Auto Increment"
        varchar100 scenario_key     UK  "시나리오 키 (greeting.welcome, nutrition.brand_connect 등)"
        varchar50  category             "인사말 / 시스템 / 버튼 / 오류 등"
        varchar20  type                 "greeting / sys / btn / err 등"
        text       content              "응답 문구"
        varchar10  status               "active / inactive / draft"
        boolean    is_deleted
        datetime   deleted_at
        varchar50  deleted_by
        datetime   created_at
        varchar50  created_by
        datetime   updated_at
        varchar50  updated_by
    }

    CHATBOT_PROMPT_TEMPLATE {
        bigint     id               PK  "Auto Increment"
        varchar50  template_code        "템플릿 코드"
        text       system_prompt        "LLM 시스템 프롬프트"
        int        version              "버전"
        boolean    is_active            "활성화 여부"
        boolean    is_deleted
        datetime   deleted_at
        varchar50  deleted_by
        datetime   created_at
        varchar50  created_by
        datetime   updated_at
        varchar50  updated_by
    }
```

---

## 2. 테이블 역할 및 관계

### ① 런타임 데이터 (대화가 진행되며 생성)

| 테이블 | 역할 | 생성 시점 |
|--------|------|----------|
| `chatbot_session` | 사용자의 대화 세션 단위 관리 | 첫 메시지 전송 시 |
| `chatbot_message` | 세션 내 모든 메시지 기록 (사용자 + AI + 시스템) | 메시지 교환마다 |
| `chatbot_action_log` | B/C/D 유형에서 발생한 외부 API 호출 이력 | API 호출마다 |

- `chatbot_session (1) : (N) chatbot_message` — 세션으로 대화 흐름 묶음
- `chatbot_session (1) : (N) chatbot_action_log` — 세션 내 API 실행 추적
- `chatbot_message (1) : (N) chatbot_action_log` — 메시지가 트리거한 API 호출 추적
- `chatbot_intent (1) : (N) chatbot_message` — AI 분류 결과를 메시지에 기록

### ② 마스터 데이터 (Admin에서 설정, 런타임에서 조회)

| 테이블 | 역할 | 조회 시점 |
|--------|------|----------|
| `chatbot_intent` | 인텐트 코드 → actionType 매핑 | AI 응답 수신 후 ActionDispatcher 진입 전 |
| `chatbot_routing_rule` | 인텐트 → AI Agent 엔드포인트 라우팅 | 인텐트 분류 후 Agent 호출 전 |
| `chatbot_scenario` | 고정 응답 문구 템플릿 | A유형 SSE 스트리밍 시 |
| `chatbot_prompt_template` | AI Agent에 전달할 시스템 프롬프트 | Agent 호출 전 |

- `chatbot_intent (N) : (1) chatbot_prompt_template` — 인텐트에 전용 프롬프트 지정, NULL이면 공통 프롬프트 사용
- `chatbot_intent (1) : (N) chatbot_routing_rule` — 인텐트마다 라우팅 규칙 지정

---

## 3. 핵심 설계 전략

### 3-1. 프로그램 흐름과 DB 연결

```
① 사용자 메시지 전송 (POST /api/chat/stream)
   → chatbot_session 조회 또는 신규 생성
   → chatbot_message INSERT (role=USER, content=사용자입력)

② Mock AI Agent 호출
   → chatbot_routing_rule 조회 (intent_code 기준, priority 오름차순)
   → agent_endpoint로 Agent 호출 → {intentCode, actionType, slots, confirmMessage, apiAction} 수신

③ chatbot_intent 조회 (intentCode 기반)
   → action_type, template_id 확인

④ ActionDispatcher 분기
   ┌─ A. PASS_THROUGH ──────────────────────────────────────────────────────┐
   │  chatbot_scenario 조회 (scenario_key 기준) → SSE 스트리밍              │
   │  chatbot_message INSERT (role=ASSISTANT, response_status=SUCCESS)       │
   └────────────────────────────────────────────────────────────────────────┘
   ┌─ B. DATA_TRANSFORM / C. AUTO_EXECUTE ──────────────────────────────────┐
   │  Mock API 호출 (apiAction.apiCode 기준)                                 │
   │  chatbot_message INSERT (role=ASSISTANT, response_status=SUCCESS/ERROR) │
   │  chatbot_action_log INSERT                                              │
   │    (chatbot_message_id, api_code, action_step=EXECUTE,                  │
   │     request/response, status, elapsed)                                  │
   └────────────────────────────────────────────────────────────────────────┘
   ┌─ D. CONFIRM_EXECUTE ────────────────────────────────────────────────────┐
   │  confirm 모달 HTML 전송 (confirmMessage + slots)                         │
   │  chatbot_message INSERT (role=ASSISTANT, confirm_message=확인문구)        │
   │  chatbot_action_log INSERT (action_step=CONFIRM)                         │
   │                                                                         │
   │  [사용자 승인] POST /api/chat/action/confirm                              │
   │    → Mock API 호출                                                       │
   │    → chatbot_action_log INSERT (action_step=EXECUTE)                     │
   └────────────────────────────────────────────────────────────────────────┘
```

### 3-2. 설계 결정 근거

**① 런타임 / 마스터 데이터 분리**

테이블을 "대화가 진행되며 생성되는 런타임 데이터"(`session`, `message`, `action_log`)와 "Admin에서 설정하고 런타임에서 조회하는 마스터 데이터"(`intent`, `routing_rule`, `scenario`, `prompt_template`)로 명확히 구분했습니다. 이 분리 덕분에 마스터 데이터 변경이 진행 중인 대화에 영향을 미치지 않으며, Admin에서 설정만 바꾸면 코드 배포 없이 챗봇 동작을 변경할 수 있습니다(No-Code 운영).

**② `chatbot_intent`에 `action_type`을 두는 이유**

RFP의 A/B/C/D 분기 처리(`ActionDispatcher`)는 코드에 하드코딩하지 않고 DB에서 조회한 `action_type`으로 결정합니다. 새로운 인텐트를 추가하거나 분기 유형을 변경할 때 소스 코드 수정 없이 Admin에서 DB 레코드만 수정하면 됩니다. API 코드(`apiCode`)는 AI Agent가 응답에 직접 포함하여 반환하므로 인텐트 테이블에 중복 저장하지 않습니다.

**③ `chatbot_message.role` 설계 — Spring AI ChatMemory 연동**

`role` 컬럼의 USER/ASSISTANT/SYSTEM 값은 Spring AI의 `ChatMemory` 인터페이스가 사용하는 메시지 역할과 1:1 대응됩니다. 대화 이력을 DB에서 조회한 뒤 `ChatMemory` 객체로 변환할 때 별도 매핑 없이 직접 사용할 수 있어, Spring AI ChatMemory 통합 비용을 최소화했습니다.

**④ `chatbot_message.slots`를 JSON 컬럼으로 두는 이유**

AI Agent가 추출하는 파라미터(`targetDate`, `deliveryType`, `mealId` 등)는 인텐트마다 구조가 다릅니다. 인텐트별로 별도 컬럼을 만들거나 별도 테이블을 두면 인텐트 추가마다 스키마를 변경해야 합니다. JSON 컬럼으로 통합하면 스키마 변경 없이 어떤 구조의 파라미터도 저장 가능합니다. D유형(CONFIRM_EXECUTE) 승인 처리 시 `slots`를 그대로 꺼내 API 요청에 사용합니다.

**⑤ `chatbot_message.confirm_message`를 별도 컬럼으로 분리한 이유**

D유형에서 AI가 보내는 확인 문구("배송일을 4월 17일로 변경할까요?")는 사용자에게 직접 표시되는 텍스트입니다. `GET /api/chat/session/{id}`로 이전 대화를 복원할 때 이 문구가 빠지면 대화 맥락이 끊깁니다. `slots`(JSON)에 함께 저장하는 방법도 있으나, 사용자 노출 텍스트(`confirmMessage`)와 API 호출용 파라미터(`targetDate`, `deliveryType`)는 성격이 다르며 같은 필드에 혼용하면 조회·표현 로직이 복잡해집니다. 명시적 컬럼으로 분리하여 Admin 로그 화면에서 직접 조회할 수 있도록 했습니다.

**⑥ `chatbot_message.response_status` 추가 이유**

AI Agent 호출 또는 후속 API 호출 결과를 메시지 단위로 기록합니다(SUCCESS / ERROR / TIMEOUT). `chatbot_action_log`의 `status_code`가 API 레벨 상태를 기록하는 반면, `response_status`는 사용자에게 전달된 메시지의 최종 처리 결과를 나타냅니다. Admin 대화 로그 화면에서 오류 메시지만 필터링하거나 타임아웃 비율을 집계할 때 message 테이블만 조회해도 됩니다.

**⑦ `chatbot_action_log`를 `chatbot_message`에서 분리한 이유**

API 호출 이력(request, response, 소요 시간, HTTP 상태)은 장애 추적과 성능 분석에 특화된 데이터입니다. `chatbot_message`에 통합하면 대화 메시지 조회 쿼리에 불필요하게 큰 JSON 컬럼이 포함되어 성능이 저하됩니다. 또한 A유형(PASS_THROUGH)은 외부 API 호출이 없으므로 해당 컬럼이 NULL이 되는 구조적 불일치가 발생합니다. 분리하면 각 테이블이 단일 책임을 가지고 Admin에서 대화 로그와 실행 로그를 독립적으로 조회·분석할 수 있습니다.

**⑧ `chatbot_action_log.chatbot_message_id` FK 추가 이유**

기존에는 `message_id(varchar)`를 문자열로 보관했습니다. `chatbot_message.id(bigint)` FK로 변경하면 JOIN 성능이 향상되고, Admin 로그 화면에서 "이 API 호출은 어떤 메시지에서 발생했나"를 즉시 조회할 수 있습니다. D유형의 CONFIRM → EXECUTE 두 단계 로그를 같은 `chatbot_message_id`로 묶어 조회하는 것도 이 FK 덕분에 가능합니다.

**⑨ `chatbot_action_log.action_step` 추가 이유**

D유형(CONFIRM_EXECUTE)은 두 단계로 진행됩니다: ① 확인 모달 표시(CONFIRM), ② 사용자 승인 후 API 실행(EXECUTE). 단일 컬럼(`action_step`)으로 두 단계를 구분하면, Admin 실행 로그에서 "확인만 하고 취소한 건수"와 "실제 실행까지 이어진 건수"를 분리 집계할 수 있습니다. B/C 유형은 `action_step=EXECUTE`만 생성됩니다.

**⑩ `chatbot_action_log`에 AuditEntity 미적용 이유**

API 실행 이력은 append-only 특성상 수정·삭제가 불필요합니다. 프로젝트의 `OperationLog` 엔티티가 동일한 이유로 AuditEntity를 상속하지 않는 기존 패턴을 따릅니다. 로그 테이블은 `created_at`, `created_by`만 보유합니다.

**⑪ `chatbot_scenario.category` / `type` / `status` 설계 이유**

`scenario_key`는 `greeting.welcome`, `nutrition.brand_connect`처럼 용도와 맥락이 key 이름 자체에 내재되어 있습니다. 런타임 코드(ActionDispatcher)가 어떤 key를 조회할지 명시적으로 결정하므로, `intent_code FK`로 시나리오를 그룹핑할 필요가 없습니다.

`category`/`type` 컬럼은 Admin 시나리오 관리 화면에서 필터·그룹핑용 메타데이터로 사용합니다. `status` 컬럼은 기존 `is_active(boolean)` + `version(int)` 조합을 단일 컬럼으로 통합한 것입니다. `active` / `inactive` / `draft` 세 상태로 "운영 중", "비활성", "초안 작성 중"을 표현하며, 문구 변경 시 `draft`로 먼저 저장하고 검토 후 `active`로 전환하는 워크플로를 지원합니다.

**⑫ `chatbot_routing_rule`의 `agent_code` / `agent_endpoint` 설계 이유**

기존 `target_type(MOCK/WEBHOOK)` + `target_endpoint`에서 `agent_code` + `agent_endpoint`로 변경했습니다. `agent_code`는 AI Agent를 식별하는 코드(예: `MOCK_AGENT`, `NUTRITION_AGENT`)로, Admin 화면에서 어떤 Agent로 라우팅되는지 사람이 읽기 쉬운 형태로 관리할 수 있습니다. POC 기간에는 `agent_endpoint=http://localhost:8080/mock/agent/chat`으로 고정하며, 수주 후 실제 AI Agent URL로 DB 레코드만 변경하면 코드 재배포 없이 전환됩니다. `priority` 컬럼은 동일 인텐트에 대한 fallback 라우팅을 지원합니다.

**⑬ `chatbot_prompt_template` PK를 `id(bigint)`로 변경한 이유**

기존 `template_code(varchar)` PK는 JPA 관계 매핑 시 문자열 FK 조인이 발생합니다. `id(bigint)` surrogate PK로 변경하면 JPA `@ManyToOne` 성능이 향상되고, `chatbot_intent.template_id` FK도 bigint 정수 조인으로 처리됩니다. `template_code`는 사람이 식별하는 비즈니스 코드로 별도 컬럼에 유지합니다. `version` 컬럼은 운영 중 프롬프트 변경 시 이전 버전을 `is_active=false`로 보존하여 즉시 롤백 가능한 구조를 유지합니다.

**⑭ `chatbot_prompt_template (1) : (N) chatbot_intent` 관계 방향**

프롬프트 템플릿이 인텐트를 소유하는 것이 아니라, 인텐트가 프롬프트 템플릿을 참조(`template_id FK`)합니다. `template_id`가 NULL이면 공통 시스템 프롬프트를 사용하고, 영양 상담처럼 전문성이 필요한 인텐트에만 전용 프롬프트를 지정합니다. 이를 통해 챗봇 전체 일관성과 특정 기능의 전문성을 동시에 확보합니다.

### 3-3. 소프트 딜리트 정책

| 테이블 | 소프트 딜리트 | 이유 |
|--------|-------------|------|
| `chatbot_session` | ✅ 적용 | 세션 이력 보존 필요 |
| `chatbot_message` | ✅ 적용 | 대화 이력 보존 필요 |
| `chatbot_action_log` | ❌ 미적용 | Append-only 로그 |
| `chatbot_intent` | ✅ 적용 | Admin 관리 대상 |
| `chatbot_routing_rule` | ✅ 적용 | Admin 관리 대상 |
| `chatbot_scenario` | ✅ 적용 | Admin 관리 대상 |
| `chatbot_prompt_template` | ✅ 적용 | Admin 관리 대상, 버전 이력 보존 |

모든 소프트 딜리트 엔티티는 `@SQLRestriction("is_deleted = false")`를 적용하여 삭제된 레코드가 자동 필터링됩니다.

---

## 4. 인덱스 전략

```sql
-- ① Admin 대화 로그 조회: 세션별 메시지 시간 순 정렬
CREATE INDEX idx_message_session_created  ON chatbot_message (session_id, created_at);

-- ② Admin 통계 대시보드: 인텐트별 메시지 집계
CREATE INDEX idx_message_intent_created   ON chatbot_message (intent_code, created_at);

-- ③ Admin 실행 로그 조회: API 코드 + HTTP 상태 필터
CREATE INDEX idx_action_api_status        ON chatbot_action_log (api_code, status_code);

-- ④ 세션별 실행 이력 조회
CREATE INDEX idx_action_session_created   ON chatbot_action_log (session_id, created_at);

-- ⑤ 메시지별 실행 이력 조회 (D유형 CONFIRM/EXECUTE 단계 조회)
CREATE INDEX idx_action_message_step      ON chatbot_action_log (chatbot_message_id, action_step);

-- ⑥ 라우팅 조회: 메시지 처리마다 호출되는 핵심 쿼리
CREATE INDEX idx_routing_intent_priority  ON chatbot_routing_rule (intent_code, priority);
```

**인덱스 설계 근거**

- `chatbot_message`는 세션 기반 조회(대화 이력 복원, Admin 로그)와 인텐트 기반 집계(통계 대시보드) 두 패턴이 주된 쿼리입니다.
- `chatbot_action_log`는 Admin 실행 로그 화면에서 API 코드 + 상태 필터가 주된 조회 패턴입니다. `chatbot_message_id + action_step` 복합 인덱스는 D유형 CONFIRM/EXECUTE 단계 분리 조회를 지원합니다.
- `chatbot_routing_rule`은 모든 메시지 처리 시 조회되므로 (intent_code, priority) 복합 인덱스가 성능에 직결됩니다.

---

## 5. Mock JSON 매핑

사용자 질문이 들어오면 Mock AI Agent가 아래 JSON을 반환하며, 각 필드는 다음 컬럼에 저장됩니다.

| Mock JSON 필드 | 저장 컬럼 | 활용 |
|---|---|---|
| `sessionId` | `chatbot_session.session_id` | 세션 조회/생성 키 |
| `messageId` | `chatbot_message.message_id` | 메시지 고유 식별자 (UK) |
| `intentCode` | `chatbot_message.intent_code` | AI 분류 결과 기록, chatbot_intent 조회 키 |
| `actionType` | `chatbot_message.action_type` | A/B/C/D 분기 결정 |
| `confidence` | `chatbot_message.confidence` | AI 신뢰도 기록, 통계 분석 |
| `message` | `chatbot_message.content` | 사용자에게 표시할 텍스트 |
| `slots` | `chatbot_message.slots` (JSON) | 추출된 파라미터 저장 (D유형 승인 시 재사용) |
| `confirmMessage` | `chatbot_message.confirm_message` | D유형 확인 UI 문구 |
| `apiAction.apiCode` | `chatbot_action_log.api_code` | 실행할 API 식별 |
| `apiAction.params` | `chatbot_action_log.request_data` | API 요청 파라미터 |

**시나리오별 `api_code` 값 (docs/scenario/*.json 기반)**

| 시나리오 | actionType | api_code |
|---|---|---|
| 주문 조회 | AUTO_EXECUTE (C) | `get_order_list` |
| 배송일 변경 | CONFIRM_EXECUTE (D) | `change_delivery_date` |
| 식단 조회 | DATA_TRANSFORM (B) | `get_diet_diary` |
| 영양 상담 | PASS_THROUGH (A) | — |
| CS 지원 | CONFIRM_EXECUTE (D) | `connect_agent` |
| 챌린지 | AUTO_EXECUTE (C) | `get_challenge_status` |

---

## 6. 통계 대시보드 구현 방안

이 ERD로 Admin 통계 대시보드(★★★) 핵심 위젯을 즉시 구현할 수 있습니다.

| 위젯 | 쿼리 대상 | 집계 기준 |
|------|---------|---------|
| 인텐트 사용 비율 | `chatbot_message.intent_code` | COUNT GROUP BY intent_code |
| API 실행 성공률 | `chatbot_action_log.status_code` | 200/비200 비율 |
| 느린 API 구간 | `chatbot_action_log.elapsed_ms` | AVG GROUP BY api_code |
| 일별 활성 사용자 | `chatbot_session.created_at` | COUNT DISTINCT user_id GROUP BY DATE |
| AI 신뢰도 분포 | `chatbot_message.confidence` | AVG, MIN, MAX GROUP BY intent_code |
| D유형 확인→실행 전환율 | `chatbot_action_log.action_step` | CONFIRM 대비 EXECUTE 비율 GROUP BY api_code |
| 메시지 오류율 | `chatbot_message.response_status` | ERROR+TIMEOUT 비율 GROUP BY action_type |

---

## 7. 미래 확장 고려사항

POC 범위를 벗어나므로 현재 미구현. 수주 후 실제 프로젝트에서 검토.

- **`chatbot_agent`**: 풀무원 AI Agent 엔드포인트 버전 관리 테이블 (`Agent별_프롬프트_관리_명세서.md` 5개 Agent 정의 참고)
- **`chatbot_agent_tool`**: Agent별 Tool 바인딩 관리
- **`chatbot_audit_log`**: Admin 화면 변경 이력 서버 DB 저장 (`감사로그_이벤트_명세서.md` 권고 — 현재 localStorage 임시 사용)