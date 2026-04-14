# /write-doc

> POC 산출물 MD 문서 작성. 현재 코드와 DB를 분석하여 정해진 형식으로 저장.

## 사용법

```
/write-doc [문서코드]

/write-doc scenario    # 01_시나리오_기획.md
/write-doc screen      # 02_화면설계.md
/write-doc intent      # 03_인텐트_액션_정의.md
/write-doc arch        # 04_아키텍처.md
/write-doc api         # 05_API_설계.md
/write-doc db          # 06_DB_설계.md
/write-doc esb         # 07_ESB_플러그인_검증.md
/write-doc springai    # 08_SpringAI_검증.md
```

---

## 실행 절차

1. `$ARGUMENTS`에서 문서 코드를 파악합니다.
2. 문서 코드에 해당하는 **분석 대상**을 읽습니다 (아래 문서별 분석 지침 참조).
3. 현재 구현 상태를 기준으로 문서를 작성합니다. 미구현 항목은 `> ⚠️ 미구현` 으로 표시합니다.
4. `docs/` 디렉토리에 저장합니다.

---

## 문서별 분석 지침 및 형식

---

### `scenario` → `docs/01_시나리오_기획.md`

**분석 대상**: `ActionDispatcher`, Mock JSON, FO 컴포넌트

```markdown
# 01. 시나리오 기획

> 작성일: {오늘 날짜}

## 구현 시나리오 목록

| # | 시나리오 | actionType | 인텐트 코드 | 출력 컴포넌트 | 상태 |
|---|----------|-----------|------------|-------------|------|
| 1 | 주문 조회 | AUTO_EXECUTE | ORDER_HISTORY | 주문 목록 카드 | ✅/⚠️ |
...

## 시나리오별 대화 흐름

### 시나리오 1 — 주문 조회 (AUTO_EXECUTE)

1. 사용자: "최근 주문 보여줘"
2. BE: AI Agent Mock → actionType=AUTO_EXECUTE
3. BE: ActionDispatcher → MockOrderController 호출
4. FO: 로딩 애니메이션 (● ● ●)
5. FO: 주문 목록 카드 렌더링

...각 시나리오 반복
```

---

### `screen` → `docs/02_화면설계.md`

**분석 대상**: Thymeleaf 템플릿, Vue.js 컴포넌트, CSS

```markdown
# 02. 화면 설계

> 작성일: {오늘 날짜}

## FO 화면 목록

| 화면 | 경로 | 템플릿 파일 |
|------|------|-----------|
| 챗봇 위젯 | (플로팅 버튼) | {파일명} |
...

## 화면별 구성

### 챗봇 위젯 (진입 구조)
[구현된 HTML 구조 기반 ASCII 다이어그램]

### 메시지 유형별 렌더링
[각 유형별 실제 구현 방식 설명]
```

---

### `intent` → `docs/03_인텐트_액션_정의.md`

**분석 대상**: `chatbot_intent` 테이블 데이터, ActionDispatcher, Mock JSON

```markdown
# 03. 인텐트·액션 정의

> 작성일: {오늘 날짜}

## 인텐트 목록

| intentCode | 설명 | actionType | 연결 API | 슬롯 |
|------------|------|-----------|---------|------|
| ORDER_HISTORY | 주문 내역 조회 | AUTO_EXECUTE | GET /mock/orders | size |
...

## actionType별 처리 흐름

### PASS_THROUGH
[구현된 SSE 스트리밍 흐름]

### DATA_TRANSFORM
[구현된 API 호출 + 가공 흐름]

### AUTO_EXECUTE
[구현된 즉시 실행 흐름]

### CONFIRM_EXECUTE
[구현된 2단계 확인 흐름]
```

---

### `arch` → `docs/04_아키텍처.md`

**분석 대상**: 전체 패키지 구조, ActionDispatcher, Security 설정, Spring AI 설정

```markdown
# 04. 아키텍처

> 작성일: {오늘 날짜}

## 시스템 구성도

[FO] ←── SSE Flux ──→ [recycle-api BE]
                            │
          ┌─────────────────┼──────────────────┐
          ↓                 ↓                  ↓
    [Mock AI Agent     [Spring AI          [Mock API
     JSON 응답]         ChatMemory]          Stub]

## 4가지 분기 처리 흐름

[ActionDispatcher 분기 구조 다이어그램]

## 패키지 구조

[현재 구현된 패키지 트리]

## 기술 스택

[실제 사용된 의존성 기준으로 작성]
```

---

### `api` → `docs/05_API_설계.md`

**분석 대상**: 모든 `@RestController` (chatbot + mock 패키지)

```markdown
# 05. API 설계

> 작성일: {오늘 날짜}

## 챗봇 API

### POST /api/chat/stream
- 설명:
- Request: {실제 DTO 필드}
- Response: SSE text/event-stream
- 인증: {설정값}

...각 API 반복

## Mock API Stub

| Method | URL | 설명 | 반환 예시 |
|--------|-----|------|---------|
...
```

---

### `db` → `docs/06_DB_설계.md`

**분석 대상**: 모든 `@Entity` 클래스, `AuditEntity`, DDL

```markdown
# 06. DB 설계

> 작성일: {오늘 날짜}

## ERD 요약

[테이블 관계 텍스트 다이어그램]

## 테이블 정의

### chatbot_session

| 컬럼 | 타입 | NULL | 설명 |
|------|------|------|------|
...

[AuditEntity 공통 컬럼 포함]

### chatbot_message
...각 테이블 반복

## DDL (MySQL 8.x)

\`\`\`sql
CREATE TABLE chatbot_session ( ... );
...
\`\`\`
```

---

### `esb` → `docs/07_ESB_플러그인_검증.md`

**분석 대상**: `.claude/commands/`, WORK-LOG.md, ESB-GUIDE.md

```markdown
# 07. ESB 플러그인 검증

> 작성일: {오늘 날짜}

## 사용한 플러그인 명령

| 명령 | 사용 횟수 | 적용 대상 | 결과 |
|------|---------|---------|------|
| /esb:entity-gen | | | |
| /esb:feature | | | |
| /esb:design | | | |
| /esb:menu | | | |

## 플러그인별 체감 결과

### /esb:entity-gen
- 생성된 파일:
- 수동 수정 필요했던 부분:
- 절감 추정 시간:

...각 플러그인 반복

## 종합 평가

- 개발 속도 기여도:
- 수주 프로젝트 적용 권장 여부:
```

---

### `springai` → `docs/08_SpringAI_검증.md`

**분석 대상**: Spring AI 관련 설정 클래스, ChatMemory 사용 코드, SSE 스트리밍 코드

```markdown
# 08. Spring AI 검증

> 작성일: {오늘 날짜}

## 적용 범위

| 항목 | 적용 여부 | 비고 |
|------|---------|------|
| InMemoryChatMemoryRepository | ✅/❌ | |
| Flux<ServerSentEvent<String>> SSE | ✅/❌ | |
| LLM 직접 호출 | ❌ | 제외 범위 |

## ChatMemory 적용 결과

- 구현 방식:
- 세션 관리 방법:
- 한계 및 주의사항:

## SSE 스트리밍 적용 결과

- 구현 방식:
- 클라이언트(FO) 연동 방법:
- 브라우저 호환성:

## 종합 평가

- 수주 프로젝트 전면 도입 권장 여부:
- 5일 일정 기준 적합성:
```

---

## 저장 규칙

| 문서 코드 | 저장 경로 |
|----------|---------|
| scenario | `docs/01_시나리오_기획.md` |
| screen | `docs/02_화면설계.md` |
| intent | `docs/03_인텐트_액션_정의.md` |
| arch | `docs/04_아키텍처.md` |
| api | `docs/05_API_설계.md` |
| db | `docs/06_DB_설계.md` |
| esb | `docs/07_ESB_플러그인_검증.md` |
| springai | `docs/08_SpringAI_검증.md` |

저장 후 출력:
```
✅ 문서 저장 완료: docs/0N_XXX.md

미구현 항목: N건 (⚠️ 표시)
다음 문서: /write-doc {다음 코드}
```
