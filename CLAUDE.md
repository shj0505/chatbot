# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

---

## 프로젝트 구조

Spring Boot 3.4.0 / Java 17 기반 Maven 모노레포. 세 개의 독립 서브프로젝트로 구성된다.

```
D:/workspace/chatbot/
├── recycle-admin/   # 챗봇 Admin (포트 8081, Form Login + Session)
├── recycle-front/   # 챗봇 FO UI (포트 8082, Form + OAuth2 + JWT)
├── recycle-api/     # 챗봇 BE 서버 (포트 8080, API Client + JWT)
└── docs/            # 설계 문서
```

활성 프로젝트는 `workspace.json`의 `activeProject`로 관리. `/esb:switch`로 전환.

---

## 빌드 및 실행

각 서브프로젝트 디렉토리에서 개별 실행한다.

```bash
# 빌드
mvn clean package

# 실행
mvn spring-boot:run

# 테스트
mvn test

# 단일 테스트 클래스 실행
mvn test -Dtest=ClassName

# 단일 테스트 메서드 실행
mvn test -Dtest=ClassName#methodName
```

서버 기동 순서: recycle-admin(8081) → recycle-front(8082) → recycle-api(8080).  
DB는 현재 H2 인메모리. MySQL 8.x로 전환 예정.

---

## 코드 아키텍처

### 피처 기반 레이어드 아키텍처

세 프로젝트 모두 동일한 패키지 구조를 따른다.

```
src/main/java/app/recycle/{module}/
├── core/       # 공통 기반 (AuditEntity, 공통 예외, 유틸, 열거형)
├── domain/     # 피처 수직 슬라이스 (아래 참조)
└── support/    # 인프라 (Security 구현체, 인터셉터, 파일 서비스, 설정)
```

**domain 패키지 내 피처 단위 구조:**

```
domain/{feature}/
├── {Feature}.java               # JPA 엔티티
├── {Feature}Repository.java     # Spring Data JPA + Specification
├── {Feature}Service.java        # 비즈니스 로직
├── {Feature}Controller.java     # REST API (/api/**)
├── {Feature}WebController.java  # Thymeleaf 뷰 컨트롤러
└── dto/                         # 요청/응답 DTO
```

새 도메인을 추가할 때는 이 구조를 그대로 따른다. 컨트롤러는 API용(`/api/**`)과 뷰용으로 분리한다.

### 공통 기반 클래스

**`AuditEntity`** — 모든 JPA 엔티티의 베이스 클래스.
- Soft delete: `isDeleted`, `deletedAt`, `deletedBy`
- `@SQLRestriction("is_deleted = false")`로 삭제된 레코드 자동 필터링
- 감사 필드: `createdAt`, `createdBy`, `updatedAt`, `updatedBy`

엔티티를 새로 만들 때는 반드시 `AuditEntity`를 상속한다.

### ORM 스택

Spring Data JPA + QueryDSL 5.1 + MyBatis 3.0을 함께 사용한다.
- 단순 CRUD: Spring Data JPA
- 동적 조건 조회: QueryDSL Specification
- 복잡한 집계/조인: MyBatis

### Security

`AbstractSecurityConfig`를 세 프로젝트가 공통으로 상속.  
admin/front: 로그인 실패 5회 → 계정 잠금, 비밀번호 90일 만료, 세션 타임아웃 1시간, 동시 세션 1개.

### 뷰 인터셉터

`AdminURIInterceptor` / `FrontURIInterceptor` 가 모든 요청에서 메뉴 데이터를 Thymeleaf 모델에 주입한다.  
뷰 컨트롤러에서 메뉴를 직접 조회하지 않는다.

---

## 챗봇 핵심 아키텍처 — 4가지 분기 처리

AI Agent 응답의 `actionType`에 따라 **`ActionDispatcher`** 가 분기한다. 분기 로직은 이 클래스에만 둔다.

| actionType | 처리 |
|------------|------|
| `PASS_THROUGH` | AI 텍스트를 SSE 스트리밍으로 그대로 전달 |
| `DATA_TRANSFORM` | API 호출 후 카드/차트 포맷으로 가공하여 전달 |
| `AUTO_EXECUTE` | API 즉시 호출 → 결과 FO에 표시 |
| `CONFIRM_EXECUTE` | 확인 UI 전송 → 사용자 승인 → API 호출 |

### AI Agent 응답 구조 (Mock 기준)

```json
{
  "sessionId": "sess_abc123",
  "messageId": "msg_001",
  "intentCode": "ORDER_HISTORY",
  "actionType": "AUTO_EXECUTE",
  "confidence": 0.95,
  "message": "최근 주문 내역을 조회해드릴게요.",
  "slots": {},
  "apiAction": { "apiCode": "ORDER_LIST", "params": {} },
  "confirmMessage": null
}
```

실제 풀무원 AI Agent 스펙 미확인. 현재는 Mock JSON 고정 응답으로 대체한다.

### FO-BE API

| API | Method | 설명 |
|-----|--------|------|
| `/api/chat/stream` | POST | 사용자 메시지 → SSE 스트리밍 응답 |
| `/api/chat/action/confirm` | POST | CONFIRM_EXECUTE 승인 → API 호출 결과 |
| `/api/chat/session/{id}` | GET | 세션 대화 이력 조회 |

### Spring AI 적용 범위

- `InMemoryChatMemoryRepository`로 세션별 대화 이력 관리
- `Flux<ServerSentEvent<String>>`으로 PASS_THROUGH 텍스트 스트리밍
- LLM 직접 호출 없음. ChatMemory + SSE 두 모듈만 사용.

---

## DB 테이블

수주 후 재활용 산출물이므로 테이블명/컬럼명을 임의로 변경하지 않는다.

| 테이블 | 역할 |
|--------|------|
| `chatbot_session` | 대화 세션 |
| `chatbot_message` | 개별 메시지 (role, content, intentCode, actionType) |
| `chatbot_action_log` | API 실행 이력 (apiCode, request, response, status) |
| `chatbot_intent` | 인텐트 정의 |
| `chatbot_scenario` | 시나리오 문구 |
| `chatbot_routing_rule` | 라우팅 규칙 |
| `chatbot_prompt_template` | 프롬프트 템플릿 |

`chatbot_message` 저장은 비동기 처리. `AuditEntity`를 상속하여 생성.

---

## FO 개발 규칙

- 기본: Thymeleaf + Vanilla JS. 챗봇 대화 영역처럼 실시간 DOM 조작이 집중되는 컴포넌트에 한해 Vue.js 부분 적용 허용.
- Chart.js 4.x는 CDN으로만 사용. Maven/npm 의존성 추가 금지.
- Mock API Stub은 `recycle-api`의 `mock` 패키지에 격리. `@RestController`로만 구현.
- 풀무원 실제 API / AI Agent 직접 연동 없음. 모든 외부 호출은 Mock Stub 대체.

---

## ESB 플러그인

Admin 기능 구현 시 ESB 플러그인을 우선 적용한다.

```bash
/esb:entity-gen   # 엔티티 + CRUD 자동 생성
/esb:feature      # 기능 페이지 뼈대 생성
/esb:design       # Bootstrap Admin UI 마크업
/esb:menu         # 메뉴 등록 (DataInitializer + SecurityConfig)
```

