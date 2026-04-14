# /add-scenario

> 새 챗봇 시나리오 추가. ActionDispatcher 분기 코드 + Mock AI JSON + Mock API Stub + FO 컴포넌트를 일관된 구조로 생성.

## 사용법

```
/add-scenario [시나리오명] --type=[A|B|C|D]

/add-scenario "포인트 조회" --type=C
/add-scenario "쿠폰 등록" --type=D
/add-scenario "배송 지역 안내" --type=A
/add-scenario "주간 식단 요약" --type=B
```

---

## 실행 절차

1. `$ARGUMENTS`에서 시나리오명과 `--type` 플래그를 파악합니다.
2. `--type`이 없으면 시나리오명을 보고 가장 적합한 유형을 추론한 뒤 사용자에게 확인합니다.
3. 아래 **생성 항목** 순서대로 진행합니다.
4. 각 파일 생성 후 체크리스트를 출력합니다.

---

## 생성 항목 (유형별)

### 공통 — 모든 유형에서 생성

#### 1. Mock AI Agent JSON (`docs/mock/`)

```json
{
  "sessionId": "sess_test",
  "messageId": "msg_{intentCode_lower}",
  "intentCode": "{INTENT_CODE}",
  "actionType": "{ACTION_TYPE}",
  "confidence": 0.95,
  "message": "{AI 응답 메시지}",
  "slots": {},
  "apiAction": null,
  "confirmMessage": null
}
```

파일 저장: `docs/mock/mock_{intentCode_lower}.json`

#### 2. ActionDispatcher 분기 추가

기존 `ActionDispatcher` 클래스의 switch/분기 블록에 새 intentCode 케이스를 추가합니다.

```java
case "{INTENT_CODE}" -> handle{ScenarioName}(agentResponse);
```

#### 3. `chatbot_intent` 초기 데이터

DataInitializer 또는 data.sql에 INSERT 추가:

```sql
INSERT INTO chatbot_intent (intent_code, name, action_type, description, is_deleted, created_by)
VALUES ('{INTENT_CODE}', '{시나리오명}', '{ACTION_TYPE}', '{설명}', false, 'SYSTEM');
```

---

### 유형A — PASS_THROUGH

**추가 생성 없음.** AI 텍스트를 SSE로 그대로 전달하므로 별도 Stub 불필요.

FO 확인 사항:
- 타이핑 커서 애니메이션이 적용된 텍스트 버블 컴포넌트 재사용 여부 확인

---

### 유형B — DATA_TRANSFORM

#### Mock API Stub (GET 조회)

`/write-mock "{시나리오명}" --type=B` 와 동일하게 생성.

#### 서버 가공 메서드

```java
private ChatResponse handleDataTransform(AgentResponse response) {
    // 1. apiAction.apiCode 기준으로 Mock API 호출
    // 2. 응답 데이터를 카드/차트 포맷으로 변환
    // 3. ChatResponse(type=CARD, payload=변환된 데이터) 반환
}
```

#### FO 카드 컴포넌트

`recycle-front/src/main/resources/templates/chatbot/components/` 에 카드 템플릿 추가:

```html
<!-- card-{scenarioName}.html -->
<div class="chat-card chat-card--{type}">
  <div class="chat-card__header">...</div>
  <div class="chat-card__body">...</div>
</div>
```

---

### 유형C — AUTO_EXECUTE

#### Mock API Stub (GET 즉시 조회)

`/write-mock "{시나리오명}" --type=C` 와 동일하게 생성.

#### 서버 실행 메서드

```java
private ChatResponse handleAutoExecute(AgentResponse response) {
    // 1. apiAction.apiCode + slots로 Mock API 즉시 호출
    // 2. 결과를 카드 포맷으로 변환
    // 3. ChatResponse(type=CARD, payload=결과) 반환
}
```

#### FO 카드 컴포넌트

유형B와 동일. 카드 템플릿 추가.

---

### 유형D — CONFIRM_EXECUTE

#### Mock API Stub (GET 상태 조회 + POST 실행)

`/write-mock "{시나리오명}" --type=D` 와 동일하게 생성. **실패 케이스 Stub 포함 필수**.

#### 서버 1단계: 확인 UI 전송

```java
private ChatResponse handleConfirmExecute(AgentResponse response) {
    // confirmMessage + slots를 FO에 전달
    // FO가 확인 모달을 띄우도록 type=CONFIRM 반환
    return ChatResponse.confirm(
        response.getConfirmMessage(),
        response.getSlots(),
        response.getApiAction()
    );
}
```

#### 서버 2단계: `/api/chat/action/confirm` 처리

`ChatActionController.confirm()` 메서드에 새 apiCode 케이스 추가:

```java
case "{API_CODE}" -> mockApiClient.post("/mock/{path}", request.getSlots());
```

#### FO 확인 모달

기존 확인 모달 컴포넌트를 재사용하고 `confirmMessage`와 슬롯 데이터를 바인딩합니다.
새 레이아웃이 필요한 경우만 `modal-{scenarioName}.html` 추가.

---

## 생성 체크리스트 출력 형식

완료 후 아래 형식으로 체크리스트를 출력합니다:

```
✅ 시나리오 추가 완료: {시나리오명} ({ACTION_TYPE})

생성/수정된 항목:
  [✅] docs/mock/mock_{intentCode}.json       — Mock AI Agent 응답
  [✅] ActionDispatcher.java                  — 분기 케이스 추가
  [✅] data.sql                               — chatbot_intent INSERT
  [✅] Mock{Name}Controller.java              — Mock API Stub (B/C/D만)
  [✅] card-{name}.html                       — FO 카드 컴포넌트 (B/C만)
  [✅] ChatActionController.java              — 2단계 confirm 처리 (D만)

E2E 확인 순서:
  1. recycle-api 재시작
  2. 챗봇 창 → "{트리거 메시지}" 입력
  3. {유형별 예상 동작} 확인
```

---

## intentCode 네이밍 규칙

| 시나리오 | intentCode |
|----------|-----------|
| 포인트 조회 | `POINT_INQUIRY` |
| 쿠폰 등록 | `COUPON_REGISTER` |
| 주문 조회 | `ORDER_HISTORY` |
| 배송일정 변경 | `DELIVERY_RESCHEDULE` |
| 식단 조회 | `DIET_INQUIRY` |
| 영양 정보 안내 | `NUTRITION_INFO` |

새 시나리오는 `{도메인}_{동작}` 형식의 UPPER_SNAKE_CASE로 작성.
