# Admin 상세 기능 — 01. 대화 내역 조회

> **대상 화면:** `docs/ui/admin/conversation.html`  
> **기능 개요:** 사용자별 대화 세션 목록과 메시지 이력을 조회합니다. 날짜·인텐트·상태 필터로 특정 대화를 빠르게 찾고, 세션 클릭 시 전체 메시지 이력을 확인합니다.  
> **관련 API:** `GET /api/admin/chatbot/sessions`, `GET /api/admin/chatbot/sessions/{id}/messages`  
> **관련 테이블:** `chatbot_session`, `chatbot_message`  
> **참고:** ERD 설계(v1.2)를 기반으로 구현 가능한 기능만 포함하며, CSAT·관리자 메모·수동 이관 기능은 제외합니다.

---

## 1. 화면 구조

```
content (display: flex)
├── .session-panel  (좌측 360px 고정)
│   ├── .filter-area
│   │   ├── <input>  세션 ID, 사용자 ID 검색
│   │   ├── <input>  날짜 범위 선택 (시작일~종료일)
│   │   └── <select #filter-intent>  인텐트 필터
│   │   └── <select #filter-status>  상태 필터 (ACTIVE / EXPIRED)
│   └── .session-list  (스크롤)
│       └── .session-item × N  ← 클릭 시 우측 패널 로드
│           ├── 세션 ID (session_id)
│           ├── 사용자 ID (user_id)
│           └── 마지막 대화 시각 (last_message_at)
│
└── .conv-panel  (우측 flex:1)
    ├── [미선택] .conv-placeholder  "세션을 선택하면 대화 내역을 확인할 수 있습니다."
    └── [선택 후]
        ├── .conv-header  세션ID + 사용자ID + 시작~종료 시각
        └── .conv-messages  (스크롤)
            ├── .bubble-user     사용자 발화 (우측 정렬)
            ├── .bubble-ai       AI 응답 (좌측 정렬) + 배지 표시
            └── .bubble-system   시스템 메시지 (중앙)
```

---

## 2. 핵심 UI 컴포넌트

- **세션 카드:** 세션 ID, 사용자 ID, 상태(ACTIVE/EXPIRED), 마지막 대화 시각 표시.
- **필터링:** 
  - 검색어: `session_id`, `user_id` 포함 검색.
  - 날짜: `chatbot_session.created_at` 범위 필터링.
  - 인텐트: `chatbot_message.intent_code` 기준 필터링.
  - 상태: `chatbot_session.status` (`ACTIVE`, `EXPIRED`) 필터링.
- **채팅 버블:** 
  - `role`별 정렬 (USER=우측, ASSISTANT=좌측, SYSTEM=중앙).
  - ASSISTANT 버블 하단에 `intent_code`, `confidence(%)`, `action_type`, `response_status` 정보를 배지로 표시.

---

## 3. 데이터 흐름

### 3.1 세션 목록 로드

```
[페이지 진입 / 필터 변경]
  └─► GET /api/admin/chatbot/sessions
        ?page=0&size=20&startDate={}&endDate={}&intentCode={}&status={}&q={}
        └─► chatbot_session 목록 (페이징)
              ↓
        renderSessionList() → .session-list 갱신
```

### 3.2 세션 클릭 → 메시지 조회

```
[.session-item 클릭]
  └─► GET /api/admin/chatbot/sessions/{sessionId}/messages
        └─► chatbot_message[] (createdAt 오름차순)
              ↓
        renderBubbles()  ← role별 버블 HTML 생성 + 메타데이터 배지 표시
```

---

## 4. API 인터페이스

| Method | 경로 | Query | 설명 |
|--------|------|-------|------|
| GET | `/api/admin/chatbot/sessions` | `page`, `size`, `startDate`, `endDate`, `intentCode`, `status`, `q` | 세션 목록 (페이징·필터) |
| GET | `/api/admin/chatbot/sessions/{id}/messages` | — | 세션 메시지 목록 (시간순) |

---

## 5. 기능 요구사항

| # | 요구사항 | 담당 |
|---|---------|------|
| R1 | 세션 목록 페이징 및 검색 (`session_id`, `user_id`) | Controller + Service |
| R2 | 날짜 범위 필터 (`startDate` ~ `endDate`) | Service |
| R3 | 인텐트 및 상태 (`ACTIVE`/`EXPIRED`) 필터 | Service |
| R4 | 세션 클릭 → 메시지 이력 버블 렌더링 (role별 정렬) | Frontend JS |
| R5 | ASSISTANT 버블에 AI 메타데이터(인텐트, 신뢰도, 액션유형) 배지 표시 | Frontend JS |

---

## 6. DB 테이블 접근

| 테이블 | 조작 | 타이밍 |
|--------|------|--------|
| `chatbot_session` | SELECT (목록, 검색, 필터) | 진입 시 / 필터 변경 시 |
| `chatbot_message` | SELECT (세션별 메시지 이력) | 세션 클릭 시 |

---

## 7. 관련 파일 목록

| 파일 | 역할 |
|------|------|
| `docs/ui/admin/conversation.html` | UI 프로토타입 (수정본) |
| `recycle-api/.../chatbotsession/ChatbotSession.java` | 세션 엔티티 |
| `recycle-api/.../chatbotmessage/ChatbotMessage.java` | 메시지 엔티티 |
