# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

---

## 프로젝트 구조

Spring Boot 3.4.0 / Java 17 기반 Maven 모노레포. 세 개의 독립 서브프로젝트로 구성된다.

```
D:/workspace/chatbot/
├── recycle-admin/   # 챗봇 Admin (포트 8081, Form Login + Session)
├── recycle-front/   # 챗봇 FO UI (포트 8082, Form + OAuth2 + JWT)
├── recycle-api/     # 챗봇 BE 서버 (포트 8080, API Client + JWT, Stateless)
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

> **Windows 환경 주의:** 시스템 PATH에 `mvn`이 없는 경우 IntelliJ 번들 Maven을 사용한다.  
> 경로: `"C:/Program Files/JetBrains/IntelliJ IDEA {버전}/plugins/maven/lib/maven3/bin/mvn"`

서버 기동 순서: recycle-api(8080) → recycle-admin(8081) → recycle-front(8082).  
DB: 세 프로젝트 모두 MySQL 8.x (`chatbot` 스키마). `application.yml`에 DB URL/계정 설정 필요.

### 초기 데이터 시드

- `recycle-admin`: `app.initData.core=true`로 설정하면 `DataInitializer`가 기본 Admin 계정·Role·Privilege·URI 메뉴·UICode를 생성한다.  
  기본 Admin 계정: `recycle-super / recycle1@#$`, `recycle-manager / manager1@#$`, `recycle-staff / staff1@#$`
- `recycle-api`: `app.initData.api=true`(기본값)면 `ChatbotDataInitializer`가 ChatbotIntent·ChatbotRoutingRule 마스터 데이터를 생성한다.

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
- Soft delete 필드: `isDeleted`, `deletedAt`, `deletedBy`  
- 감사 필드: `createdAt`, `createdBy`, `updatedAt`, `updatedBy`

**`@SQLRestriction("is_deleted = false")`** 는 `AuditEntity`가 아닌 **각 엔티티 클래스**에 직접 붙인다 (예: `Admin`, `User` 등). 이 어노테이션이 없으면 삭제된 레코드가 조회된다.

### ORM 스택

Spring Data JPA + QueryDSL 5.1 + MyBatis 3.0을 함께 사용한다.
- 단순 CRUD: Spring Data JPA
- 동적 조건 조회: QueryDSL Specification
- 복잡한 집계/조인: MyBatis (`classpath:/mappers/**/*Mapper.xml`)

### Security

**recycle-admin / recycle-front**: `AbstractSecurityConfig`를 상속한 `SecurityConfig`. Form Login + Remember-Me 세션 기반.  
- 로그인 실패 5회 → 계정 잠금, 비밀번호 90일 만료, 세션 타임아웃 1시간, 동시 세션 1개
- recycle-front는 추가로 Naver·Kakao OAuth2 소셜 로그인 지원 (`CustomOAuth2UserService`)

**recycle-api**: Stateless (세션 없음). `JwtAuthenticationFilter`가 모든 요청의 `Authorization: Bearer <token>`을 검증한다.  
- 로그인: `POST /api/auth/login` — `clientId`/`clientSecret`으로 Access Token + Refresh Token 발급  
- 토큰 갱신: `POST /api/auth/refresh`, 로그아웃: `POST /api/auth/logout` (토큰 블랙리스트 등록)  
- JWT 설정: `jwt.secret`, `jwt.token-validity-in-seconds` (application.yml)

### URI 기반 RBAC

URI 메뉴·권한 구조는 DB의 `Uri` 테이블에 저장된다. `UriRole`이 URI와 Role을 N:M으로 연결한다.  
`AdminURIInterceptor` / `FrontURIInterceptor`가 매 요청 `postHandle`에서 Thymeleaf 모델에 다음을 주입한다:
- `topNode` — 전체 메뉴 트리 (`URITopLevelVO`)
- `currentURI` — 현재 요청의 URI 매핑 정보 (`URICurrentMatching`)
- `menuHierarchy` — 브레드크럼 계층 목록 (`GetUriAncestry`)

뷰 컨트롤러에서 메뉴를 직접 조회하지 않는다. URI/메뉴 등록은 `DataInitializer` 또는 `/esb:menu` 슬래시 커맨드로 처리한다.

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
  "intentCode": "ORDER_INQUIRY",
  "actionType": "AUTO_EXECUTE",
  "confidence": 0.98,
  "message": "최근 주문 내역을 불러왔어요.",
  "slots": {},
  "apiAction": { "apiCode": "get_order_list", "params": {} },
  "confirmMessage": null
}
```

실제 풀무원 AI Agent 스펙 미확인. 현재는 `recycle-api`의 Mock Stub으로 대체한다.

### Mock Stub 엔드포인트 (recycle-api, 인증 불필요)

| 경로 | 설명 |
|------|------|
| `POST /mock/agent/chat` | Mock AI Agent — 키워드 기반으로 actionType 분기 응답 반환 |
| `POST /mock/api/{apiCode}` | Mock 비즈니스 API — `get_order_list`, `change_delivery_date`, `get_diet_diary` 지원 |

Mock 인텐트-라우팅 규칙: `ChatbotRoutingRule.targetEndpoint = http://localhost:8080/mock/agent/chat`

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

> **현재 상태:** `spring-ai-core 1.0.0-M6` 활성화 완료 (FO_02 구현 시 적용).  
> `1.0.0` GA는 Maven Central 미배포. `https://repo.spring.io/milestone` 저장소 + `1.0.0-M6` 사용.  
> M6 API: `InMemoryChatMemory` (GA 1.0.0의 `InMemoryChatMemoryRepository`와 다름).

---

## DB 테이블

수주 후 재활용 산출물이므로 테이블명/컬럼명을 임의로 변경하지 않는다.

| 테이블 | 역할 |
|--------|------|
| `chatbot_session` | 대화 세션 |
| `chatbot_message` | 개별 메시지 (role, content, intentCode, actionType) |
| `chatbot_action_log` | API 실행 이력 (apiCode, request, response, status) |
| `chatbot_intent` | 인텐트 정의 (intentCode, actionType, apiCode) |
| `chatbot_scenario` | 시나리오 문구 |
| `chatbot_routing_rule` | 라우팅 규칙 (intentCode → targetEndpoint) |
| `chatbot_prompt_template` | 프롬프트 템플릿 |

`chatbot_message` 저장은 비동기 처리. `AuditEntity`를 상속하여 생성.

---

## FO 개발 규칙

- 기본: Thymeleaf + Vanilla JS. 챗봇 대화 영역처럼 실시간 DOM 조작이 집중되는 컴포넌트에 한해 Vue.js 부분 적용 허용.
- Chart.js 4.x는 CDN으로만 사용. Maven/npm 의존성 추가 금지.
- Mock API Stub은 `recycle-api`의 `domain/mock` 패키지에 격리. `@RestController`로만 구현.
- 풀무원 실제 API / AI Agent 직접 연동 없음. 모든 외부 호출은 Mock Stub 대체.

### FO 채팅 레이아웃

채팅 페이지(`/chat`)는 사이트 헤더·푸터가 없는 전용 레이아웃을 사용한다.

```
templates/layout/layout.html       # 일반 페이지 (헤더·브레드크럼·푸터 포함)
templates/layout/layout-chat.html  # 채팅 전용 (head + content + script만)
```

`chat.html`은 `layout:decorate="~{layout/layout-chat}"` 사용.  
플로팅 위젯(`assets/js/widget.js`)은 `layout.html`에 삽입되며, `/chat` 경로에서 자동 숨김.

### FO 구현 현황

| 문서 | 기능 | 상태 | ActionType |
|------|------|------|-----------|
| FO_01 | 채팅 기본 인터페이스 (`/chat`, widget) | ✅ 완료 | 4종 분기 뼈대 포함 |
| FO_02 | 영양 상담 SSE 스트리밍 | ✅ 완료 | PASS_THROUGH |
| FO_03 | 식단/영양 카드 + Chart.js | 미구현 | DATA_TRANSFORM |
| FO_04 | 주문 카드 리스트 | 미구현 | AUTO_EXECUTE |
| FO_05 | 배송변경 2단계 확인 (Flatpickr) | 미구현 | CONFIRM_EXECUTE |

FO_02~05는 `chat.html`의 `handleActionType()` 함수 내 각 `case` 분기에 기능을 추가하는 방식으로 구현한다.

### 인증 정책 (recycle-front)

| 경로 | 접근 |
|------|------|
| `/`, `/login`, `/logout` | 비로그인 허용 |
| `/chat` | 비로그인 허용 (챗봇 공개 접근) |
| `/user/register`, `/api/public/**` | 비로그인 허용 |
| `/assets/**`, `/favicon.ico` | 비로그인 허용 |
| `/user/info`, 그 외 | 로그인 필요 |

### CORS (recycle-api)

`recycle-api/support/config/WebMvcConfig.java`에서 localhost:8082의 `/mock/**`, `/api/**` 접근을 허용한다.  
FO chat UI가 recycle-api를 직접 호출하는 구조이므로 반드시 유지해야 한다.

---

## ESB 플러그인

Admin 기능 구현 시 ESB 플러그인을 우선 적용한다.

```bash
/esb:entity-gen   # 엔티티 + CRUD 자동 생성
/esb:feature      # 기능 페이지 뼈대 생성
/esb:design       # Bootstrap Admin UI 마크업
/esb:menu         # 메뉴 등록 (DataInitializer + SecurityConfig)
```

### ESB 플러그인 검증 문서 기록 규칙

**`/esb:*` 명령어를 실행할 때마다 반드시 아래 문서에 결과를 기록한다.**

| 명령어 | 기록 파일 |
|--------|----------|
| `/esb:entity-gen` | `docs/07_ESB_플러그인_검증/entity-gen.md` |
| `/esb:feature` | `docs/07_ESB_플러그인_검증/feature.md` |
| `/esb:design` | `docs/07_ESB_플러그인_검증/design.md` |
| `/esb:menu` | `docs/07_ESB_플러그인_검증/menu.md` |
| 그 외 (`commit`, `pr`, `status` 등) | `docs/07_ESB_플러그인_검증/etc.md` |

기록 항목: 날짜, 대상(엔티티/기능/화면명), 예상 수작업 시간(분), 실제 소요 시간(분), 절감률, 특이사항.  
종합 요약은 `docs/07_ESB_플러그인_검증/README.md`에 집계한다.

---

## 기타

- recycle-api Swagger UI: `http://localhost:8080/swagger-ui/index.html`
- recycle-api는 Thymeleaf 비활성화 (`spring.thymeleaf.enabled: false`), 순수 REST API 서버
- 로그 파일 위치: `./logs` (admin), `${user.home}/logs` (api, front)
