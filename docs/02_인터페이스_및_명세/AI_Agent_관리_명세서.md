# AI Agent API Spec & 인텐트 코드 목록 (추론 초안)

> **문서 성격**: RFP 분석을 기반으로 킴이 추론한 초안.
> 풀무원 AI팀과의 **1차 협의 자료**로 활용, 확정 후 버전 업데이트 필요.
> 작성일: 2026-03-04

---

## Part 1. 인텐트 코드 정의서 (Intent Code List)

> RFP 시나리오 8개 + FO/BO 기능 구조 기반 추론. 총 32개.

### 🥗 영양 / 건강 그룹

| 인텐트 코드 | 한국어 의미 | 트리거 예시 |
|------------|-----------|-----------|
| `NUTRITION_CONSULT` | 영양 상담 요청 | "오늘 식단 어때요?", "칼로리 얼마나 먹었어요?" |
| `NUTRITION_SUMMARY` | 영양 섭취 요약 조회 | "이번 주 영양 분석해줘" |
| `HEALTH_DIAGNOSIS` | 건강 진단 결과 조회 | "내 건강검진 결과 알려줘" |
| `BLOOD_SUGAR_CHECK` | 혈당 데이터 조회 | "오늘 혈당 어때요?" |
| `BODY_RECORD_CHECK` | 바디 기록 조회 | "체중 변화 보여줘" |

### 🍱 식단 등록 그룹

| 인텐트 코드 | 한국어 의미 | 트리거 예시 |
|------------|-----------|-----------|
| `DIET_REGISTER` | 식단 등록 | "아침에 밥 먹었어요", "점심 기록할게요" |
| `DIET_MODIFY` | 식단 수정 | "아까 기록한 거 바꿔줘" |
| `DIET_DELETE` | 식단 삭제 | "오늘 아침 기록 지워줘" |
| `DIET_HISTORY` | 식단 이력 조회 | "지난주 식단 보여줘" |

### 🛍️ 제품 추천 그룹

| 인텐트 코드 | 한국어 의미 | 트리거 예시 |
|------------|-----------|-----------|
| `PRODUCT_RECOMMEND` | 제품 추천 요청 | "나한테 맞는 식단 추천해줘" |
| `PRODUCT_SEARCH` | 제품 검색 | "저칼로리 제품 있어요?" |
| `PRODUCT_DETAIL` | 제품 상세 문의 | "이 제품 성분이 뭐예요?" |
| `MENU_TODAY` | 오늘의 메뉴 조회 | "오늘 뭐 왔어요?" |

### 📦 주문 / 결제 그룹

| 인텐트 코드 | 한국어 의미 | 트리거 예시 |
|------------|-----------|-----------|
| `ORDER_INQUIRY` | 주문 내역 조회 | "내 주문 어떻게 됐어요?" |
| `ORDER_CREATE` | 주문 생성 | "이거 주문할게요" |
| `ORDER_CANCEL` | 주문 취소 | "주문 취소하고 싶어요" |
| `PAYMENT_PROCESS` | 결제 실행 | "결제할게요" |
| `PAYMENT_HISTORY` | 결제 내역 조회 | "지난달 결제 얼마예요?" |
| `SUBSCRIPTION_INFO` | 정기구독 정보 조회 | "내 구독 정보 알려줘" |

### 🚚 배송 / 일정 변경 그룹

| 인텐트 코드 | 한국어 의미 | 트리거 예시 |
|------------|-----------|-----------|
| `SCHEDULE_CHANGE` | 배송 일정 변경 | "이번 주 배송일 바꿔줘" |
| `DELIVERY_INQUIRY` | 배송 현황 조회 | "내 배송 어디 있어요?" |
| `DELIVERY_ADDRESS_CHANGE` | 배송지 변경 | "주소 바꾸고 싶어요" |
| `MENU_CHANGE` | 메뉴 변경 | "이번 주 메뉴 바꿔줘" |
| `DELIVERY_PAUSE` | 배송 일시정지 | "다음 주 배송 잠깐 멈춰줘" |

### 🏆 챌린지 그룹

| 인텐트 코드 | 한국어 의미 | 트리거 예시 |
|------------|-----------|-----------|
| `CHALLENGE_LIST` | 챌린지 목록 조회 | "챌린지 뭐 있어요?" |
| `CHALLENGE_JOIN` | 챌린지 참여 | "이 챌린지 참여할게요" |
| `CHALLENGE_MY` | 내 챌린지 현황 | "내 챌린지 진행 상황 알려줘" |
| `CHALLENGE_CERT` | 챌린지 인증 | "오늘 인증할게요" |

### 🎧 CS / 공통 그룹

| 인텐트 코드 | 한국어 의미 | 트리거 예시 |
|------------|-----------|-----------|
| `CS_GENERAL` | 일반 고객 문의 | "환불 어떻게 해요?" |
| `CS_COMPLAINT` | 불만 접수 | "제품이 잘못 왔어요" |
| `HUMAN_AGENT_REQUEST` | 상담사 연결 요청 | "사람이랑 얘기하고 싶어요" |
| `FAQ_INQUIRY` | FAQ 조회 | "이용약관 어디 있어요?" |
| `UNKNOWN` | 분류 불가 | (기타 모든 발화) |

---

## Part 2. AI Agent API Spec (추론 초안)

> 이트라이브 BFF ↔ 풀무원 AI Agent 간 통신 명세.
> **실제 확정 전까지 Mock으로 대체 개발 진행.**

### 2-1. 기본 메시지 처리 API

**요청 (BFF → 풀무원 AI)**

```http
POST /api/v1/chat/message
Authorization: Bearer {API_KEY}
Content-Type: application/json
```

```json
{
  "session_id": "sess_abc123",
  "user_id": "user_001",
  "message": "이번 주 배송일 바꾸고 싶어요",
  "context": {
    "previous_intent": "ORDER_INQUIRY",
    "step": 2,
    "collected_params": {
      "orderId": "ORD-2026-00123"
    }
  },
  "user_profile": {
    "subscription_status": "active",
    "member_grade": "VIP"
  },
  "timestamp": "2026-03-04T12:00:00+09:00"
}
```

**응답 (풀무원 AI → BFF)**

```json
{
  "session_id": "sess_abc123",
  "message_id": "msg_xyz987",
  "intent": "SCHEDULE_CHANGE",
  "confidence": 0.96,
  "agent_id": "schedule-agent-v1",
  "response_type": "action_required",
  "message": "배송일을 변경해 드릴게요. 변경하실 날짜를 선택해 주세요.",
  "action": {
    "action_id": "CHANGE_DELIVERY_DATE",
    "requires_confirm": true,
    "required_params": [
      {
        "name": "deliveryDate",
        "type": "date",
        "label": "변경할 배송일",
        "options": ["2026-03-07", "2026-03-08", "2026-03-10"]
      }
    ]
  },
  "quick_replies": ["3월 7일", "3월 8일", "3월 10일", "직접 선택"],
  "processing_time_ms": 320
}
```

---

### 2-2. response_type 종류 (협의 필요)

| response_type | 의미 | FO 처리 방식 |
|--------------|------|-----------|
| `text` | 단순 텍스트 응답 | 말풍선 표시 |
| `action_required` | 액션 실행 필요 | 파라미터 수집 → 확인 화면 → 실행 |
| `product_cards` | 제품 카드 목록 | 카드 UI 렌더링 |
| `schedule_picker` | 날짜 선택 | 달력 컴포넌트 |
| `confirm` | 사용자 확인 요청 | 확인/취소 버튼 |
| `human_handoff` | 상담사 연결 | CS 연결 UI |
| `error` | 처리 불가 | 에러 안내 |
| `fallback` | 분류 불가 (UNKNOWN) | 재질문 안내 |

---

### 2-3. 세션 초기화 API

```http
POST /api/v1/chat/session
Authorization: Bearer {API_KEY}
Content-Type: application/json
```

```json
{
  "user_id": "user_001",
  "channel": "mobile_app",
  "app_version": "3.2.1"
}
```

```json
{
  "session_id": "sess_abc123",
  "expires_at": "2026-03-04T13:00:00+09:00",
  "greeting": "안녕하세요! 디자인밀 AI 어시스턴트입니다.",
  "quick_starts": [
    "오늘 식단 등록",
    "배송 조회",
    "제품 추천받기",
    "챌린지 참여"
  ]
}
```

---

### 2-4. 에러 코드 정의 (협의 필요)

| 에러 코드 | 의미 | FO 표시 |
|----------|------|--------|
| `AI_001` | AI 응답 타임아웃 (10초 초과) | "잠시 후 다시 시도해 주세요" |
| `AI_002` | 인텐트 분류 실패 | "다시 말씀해 주시겠어요?" |
| `AI_003` | 세션 만료 | "대화가 끊겼어요. 다시 시작할게요" |
| `AI_004` | Agent 서버 오류 | "일시적 오류입니다. 불편드려 죄송합니다" |
| `AI_005` | 권한 없음 (비로그인 등) | "로그인 후 이용해 주세요" |
| `API_001` | 내부 API 호출 실패 | "처리 중 오류가 발생했습니다" |
| `API_002` | 내부 API 타임아웃 | "처리가 지연되고 있어요" |

---

## Part 3. 풀무원 AI팀과 협의해야 할 체크리스트

> 미팅 전 이 목록을 공유하고 각 항목의 확정 일정을 받아야 합니다.

### 🔴 1순위 — 없으면 개발 시작 불가

| # | 협의 항목 | 왜 필요한가 |
|---|---------|-----------|
| A1 | **인텐트 코드 확정 목록** | Admin 라우팅 규칙 드롭다운의 기초 데이터 |
| A2 | **AI Agent API 응답 JSON 스펙** | BFF 파싱 로직, FO 렌더링 분기 전체 영향 |
| A3 | **응답 방식: 스트리밍(SSE) vs 단건(REST)** | BFF 구조 자체가 달라짐 |
| A4 | **세션 관리 방식** (서버 세션 vs 스테이트리스) | 대화 컨텍스트 유지 방식 결정 |
| A5 | **인증 방식** (API Key, OAuth, JWT 중 무엇) | BFF 보안 미들웨어 설계 |

### 🟠 2순위 — 개발 도중 확정되어도 되지만 늦으면 재작업 발생

| # | 협의 항목 | 왜 필요한가 |
|---|---------|-----------|
| B1 | **response_type 전체 목록** | FO 컴포넌트 종류 결정 |
| B2 | **quick_replies 최대 개수** | FO UI 레이아웃 |
| B3 | **프롬프트 전달 위치** (system prompt에 삽입? 별도 파라미터?) | 프롬프트 에디터 설계 |
| B4 | **Agent별 담당 인텐트 확정 매핑** | Admin 라우팅 규칙 설계 |
| B5 | **에러 코드 공식 목록** | 에러 핸들링 로직 |
| B6 | **context(대화 이력) 전달 방식** | 멀티턴 대화 구조 |

### 🟡 3순위 — QA 전까지 확정

| # | 협의 항목 |
|---|---------|
| C1 | 개인정보 마스킹 처리 기준 (대화 로그 저장 시) |
| C2 | AI 응답 로그 보존 기간 |
| C3 | Rate Limiting 기준 (사용자당 분당 몇 건) |
| C4 | 버전 관리 방식 (API 버전 v1/v2 전환 계획) |

---

## Part 4. 협의 이후 진행 흐름

```
[이 문서 공유]
      │
      ▼
풀무원 AI팀 검토 (1~2일)
      │
      ├─ 수정/확정 사항 반영
      ▼
AI Integration Spec v1.0 확정 서명
      │
      ├─── 이트라이브: Mock 기반 병렬 개발 시작
      └─── 풀무원 AI팀: 실제 Agent 개발 계속
      │
      ▼
통합 테스트 (Phase 3, 약 M4)
```

> [!IMPORTANT]
> 이 문서는 추론 기반 초안입니다. 풀무원 AI팀이 이미 설계한 구조와 다를 수 있습니다.
> **"이렇게 만들라"가 아니라 "이렇게 이해했는데 맞나요?"** 확인용으로 사용하세요.
