# Admin 상세 기능 — 05. 응답 문구 관리

> **대상 화면:** `docs/ui/admin/messages.html`  
> **기능 개요:** 챗봇이 사용하는 고정 응답 문구(인사말, 시스템 안내, 버튼, 오류 등)를 관리합니다. `scenario_key` 기반으로 문구를 조회하며, 인라인 편집 및 상태(active/inactive) 토글을 통해 즉시 운영에 반영할 수 있습니다.  
> **관련 API:** `GET /api/admin/chatbot/scenarios`, `PUT /api/admin/chatbot/scenarios/{id}`, `PATCH /api/admin/chatbot/scenarios/{id}/status`  
> **관련 테이블:** `chatbot_scenario`  
> **참고:** 지정된 대상 화면의 디자인을 참고하여 UI를 구성합니다. POC 범위는 **목록·인라인 편집·활성 토글·미리보기** 입니다.

---

## 1. 화면 구조

```
content (display: flex)
├── .left-panel  (좌측 280px 고정)
│   ├── .search-box  키워드 검색 (scenario_key / 문구 내용)
│   ├── .cat-card
│   │   └── .cat-item × N  — category 기반 그룹핑 + 건수 (클릭 시 우측 필터링)
│   │       (전체 / 인사말 / 시스템 / 버튼 / 오류 등)
│   └── .preview-card  — 선택 행 문구 말풍선 미리보기
│
└── .right-panel  (우측 flex:1)
    └── .msg-card
        ├── 헤더: 현재 카테고리명 + 건수
        └── table (overflow-y: auto)
            ├── #  순번
            ├── 키 (scenario_key)  monospace badge
            ├── 유형 (type)  badge
            ├── 상태 (status)  toggle switch (active / inactive)
            ├── 문구 내용  — 평시: 텍스트 / 편집 시: textarea 교체
            └── 작업  — [편집] ↔ [저장] 토글
```

---

## 2. 핵심 UI 컴포넌트

- **카테고리 네비게이션:** `chatbot_scenario.category` 필드 기준 그룹핑. 클릭 시 우측 테이블 필터링.
- **키워드 검색:** `scenario_key` 또는 `content` 포함 여부로 실시간 필터링.
- **상태 토글:** `status` 컬럼값을 `active` 또는 `inactive`로 즉시 변경하는 스위치형 버튼.
- **인라인 편집:** "편집" 클릭 → textarea 노출 → "저장" 클릭 → `PUT /api/admin/chatbot/scenarios/{id}` 호출 → 토스트 알림.
- **미리보기 카드:** 선택 행의 `content`를 다크 배경 말풍선으로 렌더링하여 사용자에게 어떻게 보일지 미리 확인.

---

## 3. 데이터 흐름

### 3.1 목록 로드

```
[페이지 진입]
  └─► GET /api/admin/chatbot/scenarios?page=0&size=200
        └─► chatbot_scenario 전체 목록 (category, scenario_key 순)
              ↓
        renderCategories()  — 카테고리별 건수 집계 및 표시
        renderTable()       — 테이블 행 렌더링
```

### 3.2 인라인 저장

```
["저장" 버튼 클릭]
  └─► PUT /api/admin/chatbot/scenarios/{id}
        body: { content, status }
        └─► chatbot_scenario.content 업데이트
              ↓
        텍스트 뷰 전환 + 토스트 "문구가 수정되었습니다."
```

### 3.3 상태 토글

```
[상태 스위치 클릭]
  └─► PATCH /api/admin/chatbot/scenarios/{id}/status
        body: { status: 'active' | 'inactive' }
              ↓
        성공 시 행 상태 업데이트 및 토스트 알림
```

---

## 4. API 인터페이스

| Method | 경로 | Body | 설명 |
|--------|------|------|------|
| GET | `/api/admin/chatbot/scenarios` | — | 문구 목록 조회 |
| PUT | `/api/admin/chatbot/scenarios/{id}` | `{content, status}` | 문구 내용 및 상태 수정 |
| PATCH | `/api/admin/chatbot/scenarios/{id}/status` | `{status}` | 활성/비활성 상태 변경 |

---

## 5. 기능 요구사항

| # | 요구사항 | 담당 |
|---|---------|------|
| R1 | 목록 조회 (카테고리 및 scenario_key 기준 정렬) | Controller + Service |
| R2 | 카테고리별 필터링 및 키워드 검색 | Service |
| R3 | 인라인 편집 기능을 통한 content 수정 | Frontend JS |
| R4 | `active` / `inactive` 상태 토글 스위치 기능 | Frontend JS |
| R5 | 선택 행 문구 실시간 미리보기 기능 | Frontend JS |

---

## 6. DB 테이블 접근

| 테이블 | 조작 | 타이밍 |
|--------|------|--------|
| `chatbot_scenario` | SELECT (목록 조회 및 필터링) | 진입 시 / 필터 변경 시 |
| `chatbot_scenario` | UPDATE (문구 수정 및 상태 변경) | 저장 및 토글 시 |

---

## 7. 관련 파일 목록

| 파일 | 역할 |
|------|------|
| `docs/ui/admin/messages.html` | UI 프로토타입 (수정본) |
| `recycle-api/.../chatbotscenario/ChatbotScenario.java` | 시나리오 엔티티 |
| `recycle-admin/.../chatbot/scenario/ChatbotScenarioApiController.java` | REST API 컨트롤러 |
