---
name: chatbot-component
description: 챗봇 FO UI 컴포넌트 생성. actionType에 따른 메시지 버블, 카드, 확인 모달을 Thymeleaf + Vanilla JS 패턴으로 생성한다.
tools: Read, Glob, Grep, Bash, Write, Edit
---

# /chatbot-component

챗봇 FO의 UI 컴포넌트를 생성한다. 기존 컴포넌트 재사용 가능 여부를 먼저 확인하고, 신규 생성이 필요한 경우에만 만든다.

## 사용법

```
/chatbot-component [컴포넌트 유형] [--name=컴포넌트명]

/chatbot-component card --name=order        # 주문 목록 카드
/chatbot-component card --name=diet         # 식단 카드 (Chart.js 포함)
/chatbot-component card --name=delivery     # 배송 일정 카드
/chatbot-component modal --name=confirm     # CONFIRM_EXECUTE 확인 모달
/chatbot-component bubble                   # 메시지 버블 (공통 컴포넌트)
```

## 실행 절차

1. `$ARGUMENTS`에서 유형과 `--name`을 파악한다.
2. 기존 컴포넌트 목록을 확인한다.
   ```bash
   find recycle-front/src/main/resources/templates/chatbot -name "*.html"
   ```
3. 유형에 따라 해당 `templates/` 파일을 기반으로 생성한다.
4. Chart.js가 필요한 경우 (`--name=diet` 등) 차트 초기화 JS를 함께 생성한다.
5. 생성된 파일 경로와 연동 방법을 출력한다.

## 생성 파일 경로

```
recycle-front/src/main/resources/templates/chatbot/
├── components/
│   ├── card-{name}.html       # 카드 컴포넌트 (B/C 유형)
│   └── modal-{name}.html      # 모달 컴포넌트 (D 유형)
└── fragments/
    └── bubble.html            # 메시지 버블 공통 (최초 1회만)
```

## 레이아웃 규칙

- 레이아웃 상속: `layout:decorate="~{layout/layout}"`
- 컴포넌트는 `th:fragment`로 정의하여 `th:replace`로 삽입
- JavaScript는 `<script th:inline="javascript">` 인라인 또는 `layout:fragment="script"` 섹션에 작성
- jQuery 사용 가능 (기존 프로젝트에 포함됨)
- Chart.js는 CDN으로만 사용, 컴포넌트 내 `<script>` 태그로 로드

## 컴포넌트 유형별 설명

### `card` — 데이터 카드 (B/C 유형)

B(DATA_TRANSFORM) / C(AUTO_EXECUTE) 유형의 응답을 카드 형태로 렌더링.
`templates/chat-card.html` 기반으로 생성.

도메인별 카드 차이:
- `order`: 주문 번호, 메뉴명, 배송 유형, 도착 예정일, [상세보기] 버튼
- `diet`: 식단 정보 + Chart.js 영양 도넛/바 차트
- `delivery`: 현재 배송일, 변경 가능일, [배송일 변경하기] 버튼 → D 유형 트리거

### `modal` — 확인 모달 (D 유형)

CONFIRM_EXECUTE 유형의 2단계 확인 UI.
`templates/confirm-modal.html` 기반으로 생성.
[취소] / [변경 확인] 버튼 → `/api/chat/action/confirm` POST 호출.

### `bubble` — 메시지 버블 (공통)

사용자 메시지(우측)와 AI 메시지(좌측)를 렌더링하는 공통 컴포넌트.
`templates/chat-bubble.html` 기반으로 생성. 최초 1회만 생성하고 이후 재사용.

## 출력 형식

```
✅ 컴포넌트 생성 완료: {유형}-{name}

생성된 파일:
  recycle-front/src/.../chatbot/components/{유형}-{name}.html

삽입 방법:
  <div th:replace="~{chatbot/components/{유형}-{name} :: {fragmentName}}"></div>

연동 API:
  {연동되는 Mock API URL}
```
