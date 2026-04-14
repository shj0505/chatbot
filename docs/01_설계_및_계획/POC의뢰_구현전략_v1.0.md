# 풀무원 디자인밀 AI 챗봇 — POC 구현 전략

> **기준 문서**: `POC의뢰_v1.0.md` / `RFP분석_v0.1.md` | **작성일**: 2026.03.09 | **최종수정**: 2026.03.09  
> **작성자**: 킴 & AI Coding Assistant | **도구**: Antigravity AI (Claude 3.7 Sonnet) + VSCode  
> **챗봇 LLM**: POC — 모킹(하드코딩 더미) / 실제 — 풀무원 자체 AI Agent (LLM 미정)  
> **버전**: v1.1 — 배송변경 시나리오 캘린더 피커 2단계 플로우 반영

---

## 1. POC 전략 요약

| 구분 | 내용 |
|------|------|
| **목표** | 제안서 PT 시현용 고품질 프로토타입 |
| **기간** | 3~5일 |
| **기술** | Vanilla HTML/CSS/JS + iframe 위젯 |
| **데이터** | 더미 하드코딩 (실제 API 연동 없음) |
| **AI** | SSE 스트리밍 시뮬레이션 (하드코딩 응답) |
| **구현 원칙** | 완성도 < 흐름 체험 — 시나리오가 끝까지 흐르는 것 최우선 |
| **산출물** | `npx serve`로 즉시 실행 가능한 정적 파일 세트 |
| **현행 챗봇과 차별화** | MindsLab 외부 SaaS → 자체 AI Agent / Mall전용 → Mall+Care 통합 / 풀페이지 → iframe 위젯 |

---

## 2. 구현 범위

### 🔴 필수 (Must Have)

#### A. 챗봇 위젯 (FO)

```html
<!-- host.html 에 한 줄 삽입 -->
<script src="/widget.js" data-token="poc-demo"></script>
```

| 기능 | 구현 |
|------|------|
| 우하단 플로팅 버튼 | `position: fixed; bottom: 24px; right: 24px` |
| 챗봇 창 열림 | JS iframe 삽입·토글 |
| UI 독립 동작 | **iframe** (정적 파일 호환성 최우선) |
| 모바일 반응형 | CSS media query, 320px~ |

#### B. 챗봇 시작 화면

> **버튼 3개 = Mall + Care 도메인 대표** (POC의뢰 §6 디자인밀 앱 맥락)

| 버튼 | 도메인 | RFP 시나리오 |
|------|---------|------------|
| 🛍️ **배송 변경하기** | Mall | 일정변경 ← **POC 시나리오 1** |
| 📦 **주문 조회하기** | Mall | 주문, 결제 |
| 🥗 **영양 상담하기** | Care | 영양상담 ← **POC 시나리오 2** |

인사말 + 위 3개 바로가기 버튼 + 텍스트 입력창

#### C. 핵심 시나리오 2개

| 시나리오 | 도메인 | 핵심 어필 포인트 |
|----------|--------|----------------|
| 🛍️ **배송일정 변경** | Mall | Tier A~D 전부 시연 — 기술 완성도 |
| 🥗 **영양상담** | Care | AI 건강케어 차별점 — 제안 임팩트 |

**8개 시나리오 POC 처리 방침**:

| 시나리오 | POC 처리 |
|----------|----------|
| **일정변경** | ✅ 전체 플로우 구현 (Tier D 시연) |
| **영양상담** | ✅ 전체 플로우 구현 (AI 추천 어필) |
| 주문조회 / 결제 | 시작화면 버튼만 → 클릭 시 "구현 준비중" 안내 |
| 제품추천 / 식단등록 / 챌린지 / CS처리 | 미구현 |

**배송변경 플로우 (schedule_picker 2단계 Tier D)**:

| 단계 | Tier | event 타입 | 역할 | 구현 |
|------|------|-----------|------|------|
| 1 | A | `message` | "배송일을 변경해 드릴게요. 날짜를 선택해 주세요." 스트리밍 | 하드코딩 텍스트 SSE |
| 2 | B | `card` | 현재 배송정보 카드 자동 표시 | `delivery_info` 카드 렌더링 |
| 3 | D-1 | `schedule_picker` | **인라인 캘린더** — 오늘 이후 날짜만 선택 가능 | 캘린더 컴포넌트 DOM 삽입 후 ⛔ 대기 |
| 4 | D-2 | _(자동)_ | 날짜 선택 시 **변경 전/후 비교 확인 카드** 자동 삽입 | 현재일 → 선택일 비교 UI |
| 5 | D-3 | `result` | [실행] 클릭 → 1.5초 로딩 스피너 → 성공 메시지 | `setTimeout` 1500ms → 완료 버블 |

> **캘린더 UX 규칙**: 현재 배송일 이전 날짜 비활성(disabled) / 날짜 선택 즉시 캘린더 잠금(opacity 0.6) / 성공 메시지에 선택 날짜 동적 삽입

**영양상담 4-tier 흐름**:

| 순서 | Tier | 역할 | 구현 |
|------|------|------|------|
| 1 | A | "오늘 섭취 기록을 확인했어요..." 스트리밍 | 하드코딩 텍스트 SSE |
| 2 | C | 오늘 섭취 칼로리·영양소 자동 조회·표시 | 더미 nutrition_summary 카드 즉시 렌더링 |
| 3 | B | AI 맞춤 식단 추천 카드 3개 | JSON → meal_recommendation 카드 렌더링 |
| 4 | D | "닭가슴살 샐러드를 다이어리에 등록할까요?" | [등록하기] 클릭 → 완료/취소 UI |

#### D. 관리자(Admin) 화면

| 우선순위 | 화면 | SFR |
|---------|------|-----|
| 1순위 | **인텐트 관리** (intent.html) | SFR-006 |
| 2순위 | **AI Agent 관리** (agent.html) | SFR-007 |
| 3순위 | **액션(API) 카탈로그** (action.html) | SFR-008 |

### 🟡 선택 (여유 시)
프롬프트 템플릿 관리 / 대화 내역 조회 / 통계 대시보드

### 🔵 미구현 — 최소 구현 지침

| 항목 | POC 최소 구현 |
|------|-------------|
| LLM / 실제 API 연동 | 없음 (하드코딩 대체) |
| **오류 안내 UI** | "잠시 후 다시 시도해주세요" 버블 (SFR-002) |
| **상담사 연결** | 대화창 상단 고정 버튼 → alert "준비 중" |
| 보안 (인증·RBAC·OWASP) | 없음 |

---

## 3. 아키텍처 & 기술 스택

> **기술**: Vanilla HTML/CSS/JS — 빌드 도구 불필요, 위젯 embed 완벽 호환, 3~5일 POC에 최적

### 3.1 POC 아키텍처 (서버 없음)

```
[브라우저]
  └── host.html
        └── widget.js → iframe → chatbot/index.html
                                        ↓
                                 chatbot/chat.html
                                        └── ScenarioEngine.js
                                              └── 더미 JSON (하드코딩)
```

### 3.2 컴포넌트 계층 & 파일 구조

```
FO (사용자 화면)
├── host.html              고객사 페이지 시뮬
├── widget.js              플로팅 버튼, iframe 생성
├── chatbot/index.html     시작 화면, 기능 진입
└── chatbot/chat.html      대화 루프
      ├── MessageRenderer   SSE 텍스트 스트리밍
      ├── CardRenderer      카드 UI (배송정보 등)
      ├── ActionRenderer    확인 버튼, 액션 카드
      ├── ScenarioEngine    인텐트 감지 → Step 분기 → Tier 결정
      ├── scenario/delivery-change.json   배송변경 더미 시나리오
      └── scenario/nutrition-consult.json 영양상담 더미 시나리오

BO (관리자 화면)
├── admin/index.html       운영 현황 대시보드
├── admin/intent.html      인텐트 CRUD
├── admin/agent.html       AI Agent 설정
└── admin/action.html      API 카탈로그
```

### 3.3 통신 흐름 (실제 ↔ POC 대응)

> **2채널 원칙**: SSE = AI가 말하는 것 / REST POST = 사용자가 실행하는 것
>
> **현행 챗봇 실측 아키텍처**: 브라우저(Vue.js) → BFF(dmapi.pulmuone.com) → MindsLab(maum.ai) → GPT-4o → SSE 응답

| 단계 | 현행 챗봇 (실측) | 실제 프로젝트 | POC 시뮬레이션 |
|------|----------------|------------|--------------|
| 메시지 전송 | `POST norchestra.maum.ai/harmonize/dosmart` | `POST /api/chatbot/message` | JS 이벤트 직접 처리 |
| AI 텍스트 스트리밍 | SSE chunk 스트림 (GPT-4o 경유) | SSE `event: message` | `setInterval` 30ms 글자 출력 |
| 카드 데이터 수신 | 미지원 (텍스트만) | SSE `event: card` | 하드코딩 JSON 즉시 렌더링 |
| 확인 UI 요청 | 미지원 | SSE `event: confirm` | 확인 카드 DOM 삽입 후 대기 |
| 액션 실행 | 미지원 | `POST /api/chatbot/action` | 버튼 클릭 → `setTimeout` 500ms → 완료 |

---

## 4. 시나리오 대화 흐름 상세

### 4.1 배송일정 변경 (SCHEDULE_CHANGE)

```
사용자: "배송일 바꾸고 싶어요"
  ↓ ScenarioEngine: intent = SCHEDULE_CHANGE

[Tier A] AI 텍스트 스트리밍
  봇: "배송일을 변경해 드릴게요. 변경하실 날짜를 선택해 주세요."

[Tier B] 배송정보 카드 자동 표시
  ┌─────────────────────────────┐
  │ 📦 현재 배송 정보            │
  │ 상품: 7일 균형 식단          │
  │ 예정일: 2026-03-10 (화)     │
  │ 상태: 배송준비중             │
  └─────────────────────────────┘

[Tier D-1] schedule_picker — 인라인 캘린더 (⛔ 대기)
  ┌──────────────────────────────┐
  │ 📅 배송일 선택                │
  │  ‹  2026년 3월  ›            │
  │  일 월 화 수 목 금 토         │
  │  ...  [10] [11] [12] ...     │  ← 10일 이전 disabled
  └──────────────────────────────┘
        │ 예: 15일(토) 선택
        ▼ 캘린더 잠금(opacity 0.6) + 확인 카드 자동 삽입

[Tier D-2] 변경 전/후 비교 확인 카드
  ┌──────────────────────────────┐
  │ ✅ 변경 내용 확인              │
  │  현재  3월 10일(화)           │
  │    ↓                         │
  │  변경  3월 15일(토)           │
  │  [취소]              [실행]   │
  └──────────────────────────────┘
        │ [실행] 클릭
        ▼ 로딩 스피너 (1.5초 Mock 딜레이)

[Tier D-3] 결과 버블
  → [실행] 클릭: "✅ 배송일이 3월 15일(토)로 변경되었습니다."
  → [취소] 클릭: "배송일 변경을 취소했습니다."
```

### 4.2 영양상담 (NUTRITION_CONSULT)

```
사용자: "오늘 영양 확인해줘" / "식단 추천해줘"
  ↓ ScenarioEngine: intent = NUTRITION_CONSULT

[Tier A] AI 텍스트 스트리밍
  봇: "오늘 섭취 기록을 확인했어요. 영양 분석 결과를 보여드릴게요."

[Tier C] 영양 요약 카드 자동 조회·표시
  ┌─────────────────────────────┐
  │ 🥗 오늘 영양 요약            │
  │ 칼로리: 1,240 / 1,800 kcal  │
  │ 탄수화물: 58g  단백질: 32g  │
  │ 지방: 18g    [▓▓▓▓░░] 69%  │
  └─────────────────────────────┘

[Tier B] AI 맞춤 식단 추천 카드 3개
  봇: "단백질이 부족해요. 이런 식단은 어떠세요?"
  ┌──────────┐ ┌──────────┐ ┌──────────┐
  │🍗 닭가슴살│ │🍱 현미밥 │ │🫙 그릭   │
  │  샐러드  │ │된장찌개  │ │요거트+과일│
  │  320 kcal│ │  480 kcal│ │  210 kcal│
  │단백질보충│ │ 균형식단 │ │ 간식추천 │
  └──────────┘ └──────────┘ └──────────┘

[Tier D] 식단 등록 확인 카드
  봇: "닭가슴살 샐러드를 오늘 다이어리에 등록할까요?"
  ┌─────────────────────────────┐
  │ 📔 오늘 식단 다이어리 등록   │
  │  닭가슴살 샐러드 (320 kcal) │
  │  [등록하기]    [취소]        │
  └─────────────────────────────┘

  → [등록하기] 클릭: "✅ 식단이 오늘 다이어리에 등록되었습니다."
  → [취소] 클릭:    "식단 등록을 취소했습니다."
```

### 4.3 공통 예외 처리

| 상황 | 처리 |
|------|------|
| 인텐트 미인식 | "죄송해요, 다시 말씀해 주시겠어요?" (일반 응답 버블) |
| 준비중 시나리오 클릭 | "해당 기능은 현재 준비 중입니다." 안내 버블 |
| 오류 상황 | "잠시 후 다시 시도해주세요." (SFR-002) |

---

## 5. 더미 데이터 모킹 전략

> **핵심**: 모킹의 완성도가 POC 품질을 좌우 — Tier별 이벤트 타입을 정확히 구현해야 실제처럼 보임

### 5.1 Tier별 SSE 이벤트 타입

| Tier | event 타입 | 렌더러 | 자동진행 |
|------|-----------|--------|---------|
| A 패스스루 | `message` | MessageRenderer (글자 append 30ms) | ✅ 자동 |
| B 가공 후 전달 | `card` | CardRenderer (카드 UI) | ✅ 자동 |
| C 자동 실행 | `card` | CardRenderer (자동조회 결과 카드) | ✅ 자동 |
| D-1 날짜 선택 | **`schedule_picker`** | CalendarRenderer (인라인 캘린더) | ⛔ 대기 |
| D-2 변경 확인 | _(자동 연계)_ | ConfirmRenderer (현재↔변경 비교 카드) | ⛔ 대기 |
| D-3 확인 요청 | `confirm` | ConfirmRenderer (일반 확인 버튼 카드) | ⛔ 대기 |
| D-4 실행 → 결과 | `result` | ResultRenderer (완료·취소 버블) | ✅ 자동 |

> **schedule_picker 전용 UX**: 날짜 선택 → 캘린더 비활성(opacity 0.6, pointer-events:none) → 비교 확인 카드 자동 삽입 → [실행] 클릭 → 1.5초 로딩 스피너 → 완료 버블

### 5.2 더미 JSON 구조

**delivery-change.json** (배송변경 — `schedule_picker` 2단계 플로우):

```json
{
  "scenario": "SCHEDULE_CHANGE",
  "steps": [
    { "stepId": 0, "tier": "A", "event": "message",
      "content": "배송일을 변경해 드릴게요. 변경하실 날짜를 선택해 주세요." },
    { "stepId": 1, "tier": "B", "event": "card", "actionId": "get_delivery_schedule" },
    { "stepId": 2, "tier": "D", "event": "schedule_picker",
      "actionId": "change_delivery_date" },
    { "stepId": "3a", "tier": "D", "event": "result", "status": "success",
      "content": "✅ 배송일이 변경되었습니다." },
    { "stepId": "3b", "tier": "D", "event": "result", "status": "cancelled",
      "content": "배송일 변경을 취소했습니다." }
  ]
}
```

> - `card` 이벤트에서 `actionId`로 API 응답 데이터를 조회하고, `ScenarioEngine.context`에 자동 병합
> - `schedule_picker`의 `currentDate`는 context에서 자동 주입 (하드코딩 제거)
> - 성공 메시지의 날짜는 사용자 선택값으로 동적 치환 (`3a` content 무시)

**nutrition-consult.json** (영양상담):

```json
{
  "scenario": "NUTRITION_CONSULT",
  "steps": [
    { "stepId": 0, "tier": "A", "event": "message",
      "content": "오늘 섭취 기록을 확인했어요. 영양 분석 결과를 보여드릴게요." },
    { "stepId": 1, "tier": "C", "event": "card", "cardType": "nutrition_summary",
      "data": { "calories": 1240, "carbs": 58, "protein": 32, "fat": 18, "target": 1800 } },
    { "stepId": 2, "tier": "B", "event": "card", "cardType": "meal_recommendation",
      "data": { "meals": [
        { "name": "닭가슴살 샐러드", "calories": 320, "tag": "단백질 보충" },
        { "name": "현미밥 + 된장찌개", "calories": 480, "tag": "균형 식단" },
        { "name": "그릭 요거트 + 과일", "calories": 210, "tag": "간식 추천" }
      ]}},
    { "stepId": 3, "tier": "D", "event": "confirm",
      "summary": "닭가슴살 샐러드를 오늘 다이어리에 등록합니다",
      "actionId": "register_meal_diary", "payload": { "mealId": "chicken_salad" } },
    { "stepId": "4a", "tier": "D", "event": "result", "status": "success",
      "content": "✅ 식단이 오늘 다이어리에 등록되었습니다." },
    { "stepId": "4b", "tier": "D", "event": "result", "status": "cancelled",
      "content": "식단 등록을 취소했습니다." }
  ]
}
```

### 5.3 ScenarioEngine 핵심 코드

```javascript
class ScenarioEngine {
  constructor(data) { this.steps = data.steps; this.pos = 0; }

  async play() {
    while (this.pos < this.steps.length) {
      const step = this.steps[this.pos];
      if (step.event === 'result')           { this.pos++; continue; } // skip; 수동처리
      if (step.event === 'schedule_picker')  { await renderSchedulePicker(step); return; } // ⛔
      if (step.event === 'confirm')          { await renderConfirmCard(step);    return; } // ⛔
      if (step.event === 'message') { await typingDelay(); await streamText(step.content); }
      else if (step.event === 'card')        { await typingDelay(600); renderCard(step.cardType, step.data); }
      this.pos++;
      await sleep(300);
    }
    enableInput();
  }

  // schedule_picker: 날짜 선택 → 비교 확인 카드 자동 삽입
  async onDatePicked(selectedDateStr, currentDateStr) {
    disablePickerCard();                          // 캘린더 잠금
    await renderDateConfirmCard(selectedDateStr, currentDateStr);
  }

  // [실행] 클릭 → 1.5초 로딩 → 완료 버블
  async onConfirmed(selectedDateStr) {
    disableConfirmCard();
    showLoading();
    await sleep(1500);
    hideLoading();
    const msg = `✅ 배송일이 ${selectedDateStr}로 변경되었습니다.`;
    renderResult('success', msg);
    enableInput();
  }

  // [취소] 클릭
  onCancelled() {
    disableConfirmCard();
    const step = this.steps.find(s => s.status === 'cancelled');
    renderResult('cancelled', step?.content ?? '취소되었습니다.');
    enableInput();
  }
}
```

---

## 6. Admin 화면 설계

| 화면 | 목록 UI | 상세/편집 | 더미 데이터 |
|------|---------|---------|------------|
| **인텐트 관리** | 인텐트명 / 설명 / 연결Agent / 활성토글 | 키워드, Agent, 활성여부 모달 | ORDER_INQUIRY, SCHEDULE_CHANGE, NUTRITION_CONSULT |
| **AI Agent 관리** | Agent명 / 모델 / 역할 / 상태배지 | Endpoint, 연결인텐트, 파라미터 | CS_AGENT, NUTRITION_AGENT |
| **액션 카탈로그** | 액션명 / Method배지 / Endpoint / 인텐트 | 요청/응답 파라미터 스키마 | GET /api/orders, PATCH /api/delivery/schedule |

---

## 7. UI/UX 설계 시스템

```css
/* 현행 디자인밀 상담톡 실측: #00b050 | 우리 POC: #1DB97A (동일 계열, 채도 조정) */
--primary: #1DB97A;   /* 풀무원 브랜드 그린 */  --sidebar: #1A1A2E;  /* 네이비 사이드바 */
--bg: #F4F6F9;        /* 전체 배경 */            --surface: #ffffff;  /* 카드 배경 */
--font: 'Noto Sans KR'; --radius: 12px;
```

| 뷰포트 | 동작 |
|--------|------|
| > 1100px | 전체 레이아웃 (사이드바 220px) |
| ≤ 1100px | 사이드바 200px 축소 |
| ≤ 768px | 사이드바 숨김 → ☰ 햄버거 + 슬라이드인 오버레이 |
| ≤ 480px | 카드 1열, 패딩 축소 |

상세/편집 패널: `position: fixed` 오버레이 슬라이드인 → 메인 콘텐츠 너비 유지

---

## 8. 구현 일정 & 착수 체크리스트

| Day | 작업 | 산출물 | 체크 |
|-----|------|--------|------|
| **Day 1** | host.html + widget.js + chatbot/index.html | 위젯 플로팅 버튼 작동 | `[x]` |
| **Day 2** | chat.html + ScenarioEngine + 배송변경 전체 플로우 (캘린더 피커 포함) | 시나리오1 끝까지 완성 | `[x]` |
| **Day 3** | 영양상담 플로우 + nutrition-consult.json + 카드 UI | 시나리오2 끝까지 완성 | `[x]` |
| **Day 4** | admin/index + intent + agent + action (3개) | Admin 화면 완성 | `[x]` |
| **Day 5** | 전체 polish (디자인·애니) + 통합 테스트 + 데모 URL | 최종 산출물 | `[ ]` |

### 변경 이력

| 버전 | 날짜 | 변경 내용 |
|------|------|-----------|
| v1.0 | 2026.03.09 | 최초 작성 |
| v1.1 | 2026.03.09 | 배송변경 시나리오 Tier D를 `schedule_picker` 2단계 플로우로 변경 (캘린더 선택 → 변경 전/후 비교 확인 → 1.5초 로딩 → 완료) |


