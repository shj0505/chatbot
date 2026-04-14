# 풀무원 디자인밀 AI 챗봇 — 내부 POC 의뢰 RFP v1.2

> 작성일: 2026-04-13
> 작성자: 주우성 (스마트테크놀로지)
> 상태: 배포 가능

---

## 1. 의뢰 개요

| 항목 | 내용 |
|------|------|
| **의뢰명** | 풀무원 디자인밀 AI 챗봇 — 내부 POC |
| **의뢰 목적** | 실제 수주 대응 역량 선점 + ESB 플러그인 챗봇 적용 가능성 검증 |
| **수주 프로젝트** | 풀무원 디자인밀 앱 AI 챗봇 고도화 (발주처: ㈜풀무원헬스케어) |
| **POC 기간** | **5일 (2026-04-13 ~ 04-17, 이번 주 금요일까지)** |
| **수행 방식** | **바이브 코딩(AI 활용 코딩) 최대 활용** + ESB 플러그인 적용 |
| **산출물 재사용** | ERD + 설계 MD 기본 재활용, 완성도에 따라 코드도 그대로 수주 투입 검토 |

---

## 2. 프로젝트 배경

풀무원헬스케어가 디자인밀 앱에 AI 챗봇을 도입한다. 이트라이브 담당 범위는 **AI System 제외**, 아래 3가지다.

| 구분 | 내용 |
|------|------|
| **FO** | 챗봇 UI/UX 화면 개발 (웹뷰 기반) |
| **BE** | 인텐트/액션 분기 처리 + 풀무원 내부 API 연동 서버 |
| **Admin** | 챗봇 운영 관리자 화면 |

> AI System(인텐트 분류 Agent)은 풀무원이 자체 구축. 우리는 AI 응답을 받아 처리하는 **후처리 서버 + UI**를 만드는 구조.

풀무원 AI의 응답에는 `intent`와 `action` 메타데이터가 포함되며, 우리 서버는 이를 받아 **4가지 유형**으로 분기 처리한다.

| 유형 | 처리 | 예시 |
|------|------|------|
| A. 패스스루 | AI 답변 그대로 전달 | "디자인밀은 구독형 식단 서비스입니다" |
| B. 가공 후 전달 | 서버에서 데이터 포맷/카드 변환 후 전달 | 영양 데이터 → 차트/카드 UI |
| C. 자동 실행 | 서버가 즉시 API 호출 → 결과 전달 | "최근 주문 보여줘" → 주문 API 조회 |
| D. 확인 후 실행 | 확인 UI 전송 → 사용자 승인 → API 호출 | "배송일 변경할까요?" → [확인] → 변경 |

---

## 3. POC 목적

1. **ESB 플러그인 챗봇 적용 검증** — 바이브 코딩 + ESB 플러그인 조합으로 5일 안에 얼마나 만들 수 있는지 실증
2. **4가지 분기 처리 구조 구현 경험** — 수주 시 핵심 아키텍처를 POC에서 선검증
3. **산출물 선제 확보** — ERD, 설계 MD는 수주 후 즉시 재활용
4. **Spring AI 적용 가능성 검증** — ChatMemory + WebFlux SSE 활용 타당성 확인

---

## 4. AI Agent Mock 응답 스펙 (우리가 직접 정의)

> 실제 풀무원 AI Agent의 응답 포맷은 미확인. 아래는 **우리가 합리적으로 가정한 스펙**으로 개발한다.
> 수주 후 실제 스펙 확인 시 이 구조를 기준으로 조율한다.

### 4.1 공통 응답 구조

```json
{
  "sessionId": "sess_abc123",
  "messageId": "msg_001",
  "intentCode": "ORDER_HISTORY",
  "actionType": "AUTO_EXECUTE",
  "confidence": 0.95,
  "message": "최근 주문 내역을 조회해드릴게요.",
  "slots": {},
  "apiAction": null,
  "confirmMessage": null
}
```

| 필드 | 타입 | 설명 |
|------|------|------|
| `sessionId` | String | 대화 세션 ID |
| `messageId` | String | 메시지 고유 ID |
| `intentCode` | String | 인텐트 코드 (예: ORDER_HISTORY) |
| `actionType` | Enum | A/B/C/D 유형 코드 |
| `confidence` | Float | AI 분류 신뢰도 (0~1) |
| `message` | String | AI 생성 텍스트 메시지 |
| `slots` | Object | 인텐트 실행에 필요한 파라미터 |
| `apiAction` | Object | API 호출 정보 (C/D 유형에서 사용) |
| `confirmMessage` | String | 확인 UI에 표시할 요약 문구 (D 유형) |

### 4.2 유형별 Mock JSON 예시

**유형 A — PASS_THROUGH (패스스루)**
```json
{
  "sessionId": "sess_abc123",
  "messageId": "msg_001",
  "intentCode": "GENERAL_QNA",
  "actionType": "PASS_THROUGH",
  "confidence": 0.91,
  "message": "디자인밀은 풀무원의 건강한 식단 정기구독 서비스입니다. 매일 신선한 식재료로 만든 도시락을 배송해드려요.",
  "slots": {},
  "apiAction": null,
  "confirmMessage": null
}
```

**유형 B — DATA_TRANSFORM (가공 후 전달)**
```json
{
  "sessionId": "sess_abc123",
  "messageId": "msg_002",
  "intentCode": "DIET_INQUIRY",
  "actionType": "DATA_TRANSFORM",
  "confidence": 0.88,
  "message": "오늘 식단 정보입니다.",
  "slots": {
    "date": "2026-04-13"
  },
  "apiAction": {
    "apiCode": "DIET_QUERY",
    "params": { "date": "2026-04-13" }
  },
  "confirmMessage": null
}
```

**유형 C — AUTO_EXECUTE (자동 실행)**
```json
{
  "sessionId": "sess_abc123",
  "messageId": "msg_003",
  "intentCode": "ORDER_HISTORY",
  "actionType": "AUTO_EXECUTE",
  "confidence": 0.97,
  "message": "최근 주문 내역을 조회해드릴게요.",
  "slots": {
    "size": 5
  },
  "apiAction": {
    "apiCode": "ORDER_LIST",
    "params": { "size": 5 }
  },
  "confirmMessage": null
}
```

**유형 D — CONFIRM_EXECUTE (확인 후 실행)**
```json
{
  "sessionId": "sess_abc123",
  "messageId": "msg_004",
  "intentCode": "DELIVERY_RESCHEDULE",
  "actionType": "CONFIRM_EXECUTE",
  "confidence": 0.93,
  "message": "배송일을 변경해드릴게요. 내용을 확인해주세요.",
  "slots": {
    "targetDate": "2026-04-17",
    "deliveryType": "SINGLE"
  },
  "apiAction": {
    "apiCode": "DELIVERY_CHANGE",
    "params": {
      "targetDate": "2026-04-17",
      "deliveryType": "SINGLE"
    }
  },
  "confirmMessage": "2026년 4월 17일(금)로 배송일을 변경할까요?"
}
```

### 4.3 actionType 코드 정의

| 코드 | 유형 | 설명 |
|------|------|------|
| `PASS_THROUGH` | A | AI 답변 텍스트만 전달 |
| `DATA_TRANSFORM` | B | API 호출 후 서버에서 포맷 변환, 카드/차트로 가공하여 전달 |
| `AUTO_EXECUTE` | C | API 즉시 호출 → 결과 바로 표시 |
| `CONFIRM_EXECUTE` | D | 확인 화면 표시 → 승인 후 API 호출 |

---

## 5. Spring AI 검토 결과 및 적용 방향

### 적용 가능성 결론: 조건부 권장

| 항목 | 결론 |
|------|------|
| Spring AI 직접 LLM 호출 | **불필요** — AI 모델은 풀무원이 운영 |
| Spring AI SSE 스트리밍 | **활용 가능** — WebFlux `Flux<ServerSentEvent>` |
| Spring AI ChatMemory | **활용 권장** — `MessageChatMemoryAdvisor`로 대화 이력 추상화 |

### 권장 적용 방식 (5일 기준 최소 범위)

```gradle
implementation platform("org.springframework.ai:spring-ai-bom:1.0.0")
implementation "org.springframework.ai:spring-ai-core"
implementation "org.springframework.boot:spring-boot-starter-webflux"
```

- `InMemoryChatMemoryRepository`로 세션별 대화 이력 관리
- `Flux<ServerSentEvent<String>>`으로 A유형 텍스트 스트리밍
- Spring AI 전면 도입은 5일 일정과 충돌 → **2개 모듈만 선택 적용**

---

## 6. POC 범위

### 6.1 공통 전제

- **AI Agent 연동 제외** — 4.2 Mock JSON으로 대체
- **실제 풀무원 API 연동 제외** — Mock Stub으로 대체
- **바이브 코딩 최대 활용** — Claude Code, Cursor 등 AI 코딩 도구로 속도 확보
- **ESB 플러그인 적용** — Admin CRUD 위주 적용, 적용 결과 기록
- **완성도 기준** — 동작하는 것 우선, 코드 품질은 수주 후 판단

---

### 6.2 FO — 챗봇 UI/UX 상세

#### 기술 스택

| 항목 | 선택 | 비고 |
|------|------|------|
| **기본** | Thymeleaf + Vanilla JS | ESB 기존 패턴, Admin과 일관성 |
| **선택** | Vue.js (필요 시) | 실시간 상태 관리가 복잡한 경우 부분 적용 가능 |
| **차트** | Chart.js 4.x | CDN 방식으로 빠르게 적용 |

> Thymeleaf 기본 적용 원칙. 단, 챗봇 대화 영역처럼 실시간 DOM 조작이 집중되는 컴포넌트는 Vue.js로 구현 후 Thymeleaf 페이지에 마운트하는 혼용 방식도 허용.

#### [A] 챗봇 위젯 진입 구조

```
페이지 우하단 플로팅 버튼
    └→ 클릭 → 챗봇 창 슬라이드업
         ├→ 헤더: 챗봇명 + [닫기]
         ├→ 시작 화면 (첫 진입 시)
         └→ 대화 영역 (재진입 시 이전 대화 복원)
```

#### [B] 시작 화면

```
┌─────────────────────────────┐
│  안녕하세요! 디자인밀 챗봇입니다.  │
│  무엇을 도와드릴까요?           │
│                             │
│  [주문 조회]  [배송 변경]      │
│  [포인트 확인] [영양 상담]     │
└─────────────────────────────┘
```

#### [C] 대화 영역 — 메시지 유형별 렌더링

| 유형 | 정렬 | 스타일 |
|------|------|-------|
| 사용자 메시지 | 우측 | 배경 채운 버블 |
| AI 텍스트 답변 | 좌측 | 흰 버블, 타이핑 스트리밍 효과 |
| AI 카드 답변 | 좌측 | 카드 컴포넌트 삽입 |
| 시스템 메시지 | 중앙 | 회색 텍스트 |

---

#### [D] AI 답변 유형별 출력 컴포넌트

**유형 A — 텍스트 스트리밍**
```
AI: ▌(타이핑 커서) → SSE 토큰 단위 스트리밍
    → 완료 시 [관련 기능 바로가기] 버튼 노출 (선택)
```
- 마크다운 렌더링 지원 (볼드, 리스트, 줄바꿈)
- CSS blink 타이핑 커서 애니메이션

---

**유형 B — 가공 데이터 카드 / 차트**

*주문 목록 카드*
```
┌────────────────────────────┐
│ 📦 2026-04-10 주문         │
│ 그릴드 치킨 샐러드 외 2건    │
│ 정기배송 | 내일(4/11) 도착  │
│           [상세보기] >      │
└────────────────────────────┘
```

*영양 정보 카드 + 차트 (Chart.js)*
```
┌────────────────────────────┐
│ 오늘의 영양 섭취 현황        │
│  [도넛 차트: 탄/단/지 비율] │
│  탄수화물 ████░ 180g/250g  │
│  단백질   ███░░  60g/80g   │
│  지방     ██░░░  35g/60g   │
│  칼로리 합계: 1,240 kcal   │
└────────────────────────────┘
```

차트 구현 스펙:

| 차트 | 용도 | 구현 |
|------|------|------|
| 도넛 차트 | 탄수화물/단백질/지방 비율 | Chart.js Doughnut |
| 수평 바 차트 | 영양소 목표 달성률 | Chart.js Bar (horizontal) |
| 바 차트 | 일별 칼로리 트렌드 (7일) | Chart.js Bar |

*배송 일정 카드*
```
┌────────────────────────────┐
│ 📅 다음 배송 일정           │
│ 2026-04-14 (화) 오전 수령  │
│ 메뉴: 그릴드 연어 + 현미밥   │
│ [배송일 변경하기]          │
└────────────────────────────┘
```

---

**유형 C — 자동 실행 결과 표시**
```
사용자: "최근 주문 보여줘"
AI: ● ● ●  (로딩)
AI: 최근 주문 내역입니다.
    [주문 카드 목록]
```

---

**유형 D — 확인 후 실행 (2단계)**

1단계: 확인 화면
```
┌──────────────────────────┐
│ 변경 내용 확인            │
│ 현재: 2026-04-14 (화)    │
│ 변경: 2026-04-17 (금)    │
│                          │
│   [취소]    [변경 확인]   │
└──────────────────────────┘
```

2단계: 실행 결과
```
→ 로딩 스피너 (API 호출 중)
→ 성공: "배송일이 4월 17일로 변경되었습니다. ✓"
→ 실패: "변경에 실패했습니다." + [상담사 연결]
```

---

#### [E] Form 입력 컴포넌트

**배송일 선택 — 달력 팝업**
- 배송 가능일만 활성화 (Mock 데이터로 구현)
- 단일 선택 / 주기 선택 모드 구분

**주소 입력 — 2단계**
- 우편번호 검색 (다음 주소 API 연동 or Mock)
- 기본주소 자동 입력 + 상세주소 직접 입력

**메뉴/식단 선택**
- 음식 검색 + 체크박스 목록
- 선택 칼로리 합산 표시 + [등록하기]

**쿠폰 코드 입력**
- 텍스트 입력 + [적용] 버튼
- 유효/무효 결과 메시지

---

#### [F] 공통 UI 컴포넌트

**로딩**: `● ● ●` bounce 애니메이션
**오류**: 안내 문구 + [다시 시도] [상담사 연결]
**Quick Reply**: 입력창 위 바로가기 버튼 ([주문 조회] [배송 변경] ...)

---

#### [G] 구현 시나리오 (A/B/C/D 유형 각 1개 이상 포함)

| # | 시나리오 | 분기 유형 | 출력 컴포넌트 |
|---|----------|----------|-------------|
| 1 | **주문 조회** | C. 자동실행 | 주문 목록 카드 |
| 2 | **배송일정 변경** | D. 확인 후 실행 | 배송일 카드 → 달력 폼 → 확인 화면 |
| 3 | **식단 조회** | B. 가공 후 전달 | 식단 카드 + 영양 차트 |
| 4 | **영양 정보 안내** | A. 패스스루 | 텍스트 스트리밍 |
| + | **쿠폰 등록** | D. 확인 후 실행 | 쿠폰 코드 폼 → 확인 화면 (여유 시) |
| + | **포인트 조회** | C. 자동실행 | 포인트 정보 카드 (여유 시) |

> 최우선: 1~4번 (A/B/C/D 각 1개 이상 확보). 5, 6번은 여유분.

---

### 6.3 BE — 챗봇 처리 서버

#### 전체 구조

```
[FO 챗봇] ←─ SSE Flux ─→ [챗봇 BE 서버]
                               │
             ┌─────────────────┼───────────────┐
             ↓                 ↓               ↓
       [Mock AI Agent      [Spring AI      [Mock API
        JSON 응답]          ChatMemory]     Stub]
```

#### 핵심 구현 항목

| 항목 | 내용 |
|------|------|
| Mock AI Agent 응답 | 섹션 4.2의 JSON으로 하드코딩 (유형별 A/B/C/D) |
| 4가지 분기 처리 | `ActionDispatcher` 클래스로 actionType 분기 |
| Spring AI ChatMemory | 세션별 대화 이력 관리 |
| WebFlux SSE 스트리밍 | `Flux<ServerSentEvent<String>>` → FO |
| Mock API Stub | 시나리오별 필요 API (최소 8~10개) |
| 대화 로그 저장 | `chatbot_message` 비동기 저장 |
| 오류 처리 | 타임아웃, API 실패, 포맷 오류별 응답 |

#### FO-BE 인터페이스

| API | Method | 설명 |
|-----|--------|------|
| `/api/chat/stream` | POST | 사용자 메시지 → SSE 스트리밍 응답 |
| `/api/chat/action/confirm` | POST | D유형 실행 승인 → API 호출 결과 |
| `/api/chat/session/{id}` | GET | 세션 대화 이력 조회 |

#### Mock API Stub 목록 (시나리오 4개 기준)

| 시나리오 | API | 비고 |
|----------|-----|------|
| 주문 조회 | GET /mock/orders | 주문 목록 더미 |
| 배송일정 변경 | GET /mock/delivery/schedule | 현재 배송일 조회 |
| 배송일정 변경 | POST /mock/delivery/change | 배송일 변경 처리 |
| 식단 조회 | GET /mock/diet | 오늘 식단 더미 |
| 식단 영양 | GET /mock/diet/nutrition | 영양 정보 더미 |
| 공통 | POST /mock/cs/submit | 상담사 접수 |

---

### 6.4 Admin — 챗봇 관리자 화면

ESB 플러그인 우선 적용. **최소 4개** 구현. 5일 일정상 바이브 코딩으로 속도 확보.

| # | 기능 | 설명                         | 우선순위 |
|---|------|----------------------------|---------|
| 1 | **대화 로그 조회** | 대화 이력 목록/상세, 날짜·인텐트 필터     | ★★★ |
| 2 | **통계 대시보드** | 인텐트 비율, 실행 성공률 차트          | ★★★ |
| 3 | **시나리오 문구 관리** | 응답 문구 CRUD (추가적인 응답 멘트 관리) | ★★☆ |
| 4 | **실행 로그 조회** | API 호출 이력, 성공/실패           | ★★☆ |
| 5 | **인텐트 관리** | 인텐트 CRUD                   | ★☆☆ |
| 6 | **프롬프트 템플릿 관리** | CRUD + 버전 관리               | ★☆☆ |
| 7 | **라우팅 규칙 관리** | 인텐트 → 해당하는 ai agent 연결     | ★☆☆ |

---

## 7. 기술 스택

| 레이어 | 스택 |
|--------|------|
| **BE** | Spring Boot 3.x (ESB 기반), Java 17+ |
| **BE - AI 연동** | Spring AI `spring-ai-core` (ChatMemory 한정) |
| **BE - 스트리밍** | Spring WebFlux `Flux<ServerSentEvent>` |
| **FO** | Thymeleaf + Vanilla JS (기본) / Vue.js 부분 혼용 허용 |
| **차트** | Chart.js 4.x (CDN) |
| **DB** | MySQL 8.x |
| **Mock** | `@RestController` Stub (간단하게) |
| **빌드** | Gradle (ESB 기반) |

### ESB 플러그인 적용

| 플러그인 | 적용 대상 |
|---------|----------|
| `esb:entity-gen` | Admin CRUD 엔티티 (Intent, Scenario, ActionCatalog 등) |
| `esb:feature` | Admin 기능 페이지 뼈대 생성 |
| `esb:design` | Admin UI 마크업 |
| `esb:menu` | Admin 메뉴 등록 |

### 바이브 코딩 가이드

| 도구 | 활용 영역 |
|------|----------|
| Claude Code | 분기 처리 로직, API 설계, Mock 스텁 생성 |
| ESB 플러그인 | Admin CRUD 엔티티/화면 자동 생성 |
| AI 코딩 도구 | FO 챗봇 컴포넌트, Chart.js 차트, Form UI |

---

## 8. 산출물

### 8.1 ERD (챗봇 전용 테이블 — 수주 후 재활용)

| 테이블 | 내용 |
|--------|------|
| `chatbot_session` | 대화 세션 (sessionId, userId, createdAt) |
| `chatbot_message` | 개별 메시지 (role, content, intentCode, actionType) |
| `chatbot_action_log` | API 실행 이력 (apiCode, request, response, status) |
| `chatbot_intent` | 인텐트 정의 (intentCode, name, actionType) |
| `chatbot_scenario` | 시나리오 문구 (intentCode, content, version) |
| `chatbot_routing_rule` | 라우팅 규칙 (intentCode, priority, targetScenario) |
| `chatbot_prompt_template` | 프롬프트 템플릿 (templateCode, content, version, isActive) |

### 8.2 실제 구현 애플리케이션

- 내부 개발 서버 배포 (접속 URL 제공)
- 시나리오 4개 (A/B/C/D 각 1개 이상) E2E 동작
- Admin 4개 기능 동작

### 8.3 기획 문서 (MD)

| 파일 | 내용 |
|------|------|
| `01_시나리오_기획.md` | 시나리오별 대화 흐름 + 분기 유형 |
| `02_화면설계.md` | FO + Admin 화면 구성 + 스크린샷 |
| `03_인텐트_액션_정의.md` | 인텐트 목록 + 분기 유형 + 연결 API |

### 8.4 개발 문서 (MD)

| 파일 | 내용 |
|------|------|
| `04_아키텍처.md` | 시스템 구성도 + 4가지 분기 흐름도 |
| `05_API_설계.md` | API 목록 (URL, Request/Response) |
| `06_DB_설계.md` | ERD + 주요 컬럼 상세 |
| `07_ESB_플러그인_검증.md` | 플러그인별 사용 결과 + 체감 절감률 |
| `08_SpringAI_검증.md` | ChatMemory + SSE 적용 결과 |

---

## 9. 5일 일정 (2026-04-13 ~ 04-17)

| 일 | 날짜 | 주요 활동 | 체크포인트 |
|----|------|----------|-----------|
| **Day 1** | 4/13 (월) | DB 설계(ERD) + ESB entity-gen으로 Admin 엔티티 생성, Mock AI Agent 응답 JSON 정의, Mock API Stub 구성, Spring AI 의존성 + ChatMemory 세팅 | ERD 확정 + Mock 응답 동작 확인 |
| **Day 2** | 4/14 (화) | FO 챗봇 기본 UI (위젯 + 대화 영역), A/B 유형 구현, 텍스트 스트리밍 SSE 연결 | 챗봇 창 열림 + 텍스트 스트리밍 동작 |
| **Day 3** | 4/15 (수) | C/D 유형 구현 (주문 조회 카드, 배송일정 변경 확인 UI), Chart.js 영양 차트, Form 컴포넌트 | 시나리오 4개 E2E 동작 |
| **Day 4** | 4/16 (목) | Admin 4개 기능 (대화 로그, 대시보드, 시나리오 문구, 액션 카탈로그), 내부 서버 배포 | Admin 동작 + 서버 접속 URL 확보 |
| **Day 5** | 4/17 (금) | MD 문서 8개 작성, ESB + Spring AI 검증 기록, 버그 수정, 데모 준비 | 산출물 전체 제출 + 데모 |

---

## 10. 제외 범위

| 항목 | 비고 |
|------|------|
| AI Agent(LLM) 직접 연동 | Mock 대체 |
| 풀무원 실제 API 연동 | Mock Stub 대체 |
| 보안 요구사항 (OWASP 등) | 제외 |
| 성능 최적화 | 동작 확인 수준 |
| 기존 BO 개선 (카테고리/NDP) | 제외 |
| 상담사 실시간 연결 | UI 안내만 구현 |

---

## 11. 평가 기준 및 재사용 판단

| 항목 | 기준 |
|------|------|
| **동작 여부** | 시나리오 A/B/C/D 각 1개 이상 E2E 동작 |
| **FO 컴포넌트** | 차트 1종 이상 + Form 2종 이상 |
| **Admin** | 최소 4개 메뉴 동작 |
| **ESB 플러그인** | 활용 결과 기록 |
| **Spring AI** | ChatMemory or SSE 중 1가지 이상 적용 |
| **산출물** | ERD + MD 8개 제출 |

**산출물 재사용 판단 기준 (POC 완료 후)**

| 항목 | 재사용 조건 |
|------|------------|
| ERD + 설계 MD | 무조건 재활용 |
| 코드 (FO/BE/Admin) | 완성도 70% 이상이면 수주 후 이어쓰기 검토 |
| API 스펙 | 풀무원 AI Agent 실제 스펙 확인 후 조율 |

---

## 12. 문의

궁금한 점은 슬랙 또는 직접 연락주세요.
주우성 리더 / 스마트테크놀로지
