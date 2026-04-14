# /write-feature

> 기능별 요구사항 기획 문서 작성 (`/esb:feature` 호환 MD 형식)

## 사용법

```
/write-feature [기능명]
/write-feature "대화 로그 조회" --admin
/write-feature "챗봇 UI" --front
/write-feature "채팅 스트리밍 API" --api
```

---

## 실행 절차

1. `$ARGUMENTS`에서 기능명과 `--admin` / `--front` / `--api` 플래그를 파악합니다.
2. 플래그가 없으면 사용자에게 어떤 프로젝트인지 물어봅니다.
3. 아래 **문서 형식**에 맞게 작성합니다.
4. `docs/features/feature-[기능명-영문-kebab].md` 로 저장합니다.
5. 저장 후 `/esb:feature docs/features/feature-xxx.md` 사용 안내를 출력합니다.

---

## 문서 형식

### 공통 헤더 (모든 프로젝트)

```markdown
# Feature: [기능명]

> 작성일: [오늘 날짜]
> 프로젝트: [recycle-admin | recycle-front | recycle-api]
> 우선순위: [★★★ | ★★☆ | ★☆☆]
> 관련 시나리오: [RFP 시나리오 번호 또는 없음]

## 개요

[기능의 목적과 역할을 2~3문장으로 설명]

## Target

- [ ] Admin (recycle-admin :8081)
- [ ] Front (recycle-front :8082)
- [ ] API (recycle-api :8080)
```

---

### [ADMIN 전용 섹션]

recycle-admin 프로젝트인 경우 아래 섹션을 포함합니다.

```markdown
## 메뉴 등록

| 메뉴 경로 | URL | 권한 |
|----------|-----|------|
| 상위메뉴 > 하위메뉴 | /admin/xxx | ROLE_ADMIN |

## Data Fields

| 필드명 | 타입 | 필수 | 설명 |
|--------|------|:----:|------|
| 필드 | Text 100자 | O | |

> 타입 참고: Text N자 / 장문 / 숫자 / 예/아니오 / 날짜 / 날짜시간 / Select(A,B,C)

## CRUD 정의

| 기능 | URL | Method | 설명 |
|------|-----|--------|------|
| 목록 | /admin/xxx | GET | 페이징, 검색 필터 |
| 상세 | /admin/xxx/{id} | GET | |
| 등록 | /admin/xxx | POST | |
| 수정 | /admin/xxx/{id} | PUT | |
| 삭제 | /admin/xxx/{id} | DELETE | |

## 검색 필터

| 필터 | 타입 | 설명 |
|------|------|------|
| 기간 | 날짜 범위 | |
| 키워드 | Text | |

## 권한 (RBAC)

| 기능 | 허용 권한 |
|------|----------|
| 목록/조회 | ROLE_ADMIN, ROLE_MANAGER |
| 등록/수정/삭제 | ROLE_ADMIN |

## 화면 구성

[ASCII 또는 텍스트로 주요 화면 레이아웃 설명]

## Additional Options

- 페이징: 20건/페이지
- 정렬: 등록일 내림차순 기본
- [기타 옵션]
```

---

### [FRONT 전용 섹션]

recycle-front 프로젝트인 경우 아래 섹션을 포함합니다.

```markdown
## 화면 설계

### [화면명]

```
┌──────────────────────────────────┐
│  화면 제목                        │
│                                  │
│  [주요 UI 요소 ASCII 표현]         │
│                                  │
└──────────────────────────────────┘
```

## 사용자 시나리오

| 단계 | 사용자 행동 | 시스템 반응 |
|------|-----------|-----------|
| 1 | | |
| 2 | | |

## 연동 API

| 기능 | Method | URL | 비고 |
|------|--------|-----|------|
| | GET/POST | /api/xxx | |

## Data Fields

| 필드명 | 타입 | 필수 | 설명 |
|--------|------|:----:|------|

## 예외/오류 처리

| 케이스 | 처리 방식 |
|--------|---------|
| 네트워크 오류 | 오류 메시지 + [다시 시도] 버튼 |
| 데이터 없음 | 빈 상태 안내 문구 |

## Additional Options

- 인증 필요 여부: [예/아니오]
- 소셜 로그인 연동: [해당 시 명시]
- [기타 옵션]
```

---

### [API 전용 섹션]

recycle-api 프로젝트인 경우 아래 섹션을 포함합니다.

```markdown
## API 명세

### [API명]

| 항목 | 내용 |
|------|------|
| Method | GET / POST / PUT / DELETE |
| URL | /api/xxx |
| 인증 | JWT Bearer Token 필요 / 불필요 |
| 설명 | |

**Request**
```json
{
  "field": "type"
}
```

**Response**
```json
{
  "field": "type"
}
```

## Mock Stub 정의

| API | 파일/클래스 | 반환 데이터 |
|-----|-----------|-----------|
| GET /mock/xxx | MockXxxController | 더미 목록 JSON |

## 비즈니스 로직

1. [처리 순서 1]
2. [처리 순서 2]

## 에러 코드

| 코드 | HTTP Status | 설명 |
|------|------------|------|
| ERR_001 | 400 | |
| ERR_002 | 404 | |

## DB 영향

| 테이블 | 작업 | 비고 |
|--------|------|------|
| chatbot_xxx | INSERT / SELECT | |

## Additional Options

- Rate Limiting: [해당 시 명시]
- 캐싱 전략: [해당 시 명시]
```

---

## 저장 규칙

| 프로젝트 | 저장 경로 예시 |
|---------|--------------|
| Admin | `docs/features/feature-chat-log.md` |
| Front | `docs/features/feature-chat-ui.md` |
| API | `docs/features/feature-chat-stream.md` |

저장 후 출력:
```
✅ 문서 저장 완료: docs/features/feature-xxx.md

다음 명령어로 구현을 시작하세요:
/esb:feature docs/features/feature-xxx.md
```
