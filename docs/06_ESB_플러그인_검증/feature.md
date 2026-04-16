# /esb:feature 사용 기록

> MD 기능 요청서 또는 자연어 요청을 분석하여 기능 페이지 뼈대 구현

---

## 사용 기록

| # | 날짜 | 대상 기능 | 예상 수작업(분) | 실제 소요(분) | 절감률 | 메모 |
|---|------|----------|--------------|-------------|------|------|
| 1 | 2026-04-15 | FO_01 채팅 기본 인터페이스 (`chat.html`, `widget.js`) | 90 | 9 | 90% | front-only, recycle-api CORS 추가 포함 |
| 2 | 2026-04-15 | FO_02 영양 상담 SSE 스트리밍 (PASS_THROUGH) | 120 | 35 | 71% | spring-ai-core M6 버전 이슈 해결 포함 |

---

## 특이사항 / 후처리 항목

### #1 — FO_01 채팅 기본 인터페이스 (2026-04-15)

**생성 파일 (5개):**
- `recycle-front/domain/chat/ChatWebController.java`
- `recycle-front/templates/layout/layout-chat.html` (채팅 전용 최소 레이아웃)
- `recycle-front/templates/chat/chat.html` (채팅 UI + ActionDispatcher JS 분기)
- `recycle-front/assets/js/widget.js` (플로팅 버튼)
- `recycle-api/support/config/WebMvcConfig.java` (CORS — FO→API 직접 호출용)

**수정 파일 (4개):**
- `FrontDataInitializer.java` — `initChatUri()` 별도 메서드 추가
- `messages/uri.properties` — `uri.front.chat=AI 상담` 추가
- `templates/layout/layout.html` — 플로팅 위젯 삽입

**패턴 특이사항:**
- `chat.html`은 일반 `layout.html`이 아닌 `layout-chat.html`(사이트 헤더/푸터 없음) 사용
- ActionDispatcher 4종 분기(PASS_THROUGH/DATA_TRANSFORM/AUTO_EXECUTE/CONFIRM_EXECUTE)를 JS 레벨에 미리 설계 — FO_02~05 구현 시 해당 분기에 기능만 추가하면 됨
- PASS_THROUGH는 FO_02에서 SSE EventSource로 교체 예정 (현재는 AJAX fallback)

---

---

### #2 — FO_02 영양 상담 SSE 스트리밍 (2026-04-15)

**생성 파일 (6개):**
- `recycle-api/domain/mock/MockAgentService.java` — 컨트롤러에서 Mock 로직 분리
- `recycle-api/domain/chat/dto/ChatRequest.java` — `{sessionId, content}` DTO
- `recycle-api/domain/chat/ChatService.java` — 전체 DB 흐름 + SSE Flux + ChatMemory
- `recycle-api/domain/chat/ChatController.java` — `/api/chat/stream`, `/api/chat/greeting`
- `recycle-api/support/config/SpringAiConfig.java` — `InMemoryChatMemory` 빈

**수정 파일 (5개):**
- `recycle-api/pom.xml` — spring-ai-core 1.0.0-M6 + BOM + spring-milestones 저장소
- `recycle-api/domain/mock/MockAiAgentController.java` — MockAgentService 위임
- `recycle-api/support/security/SecurityConfig.java` — `/api/chat/**` permitAll
- `recycle-api/support/config/ChatbotDataInitializer.java` — GREETING/NUTRITION_CONSULT 시나리오 시드
- `recycle-front/templates/chat/chat.html` — marked.js + fetch SSE 파서 + 타이핑 커서

**패턴 특이사항:**
- spring-ai-core 1.0.0 GA는 Maven Central 미배포 → 1.0.0-M6 (spring-milestones) 사용
- M6 API: `InMemoryChatMemory` (GA 1.0.0은 `InMemoryChatMemoryRepository` + `MessageWindowChatMemory`)
- EventSource는 GET만 지원 → `fetch()` + `ReadableStream` reader로 POST SSE 구현
- PASS_THROUGH 텍스트 우선순위: `chatbot_scenario.content` (DB) > `agentResp.message` (Mock 폴백)
- ASSISTANT 메시지 저장: `CompletableFuture.runAsync()` (스트림 블로킹 없음)

---

## 체감 평가

- **생성 품질:** 상 — 레이아웃 분리, PII 필터, 자동 스크롤, 퀵 리플라이, 3-dot 로딩까지 한 번에 생성됨
- **후처리 필요 정도:** 하 — UX 스타일 적용은 `/esb:design`으로 분리 예정, 로직 수정 없음
- **재사용 가능성:** 상 — FO_02~05에서 `handleActionType()` 분기 함수만 확장하면 됨
