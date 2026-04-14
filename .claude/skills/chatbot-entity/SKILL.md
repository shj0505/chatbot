---
name: chatbot-entity
description: chatbot 도메인 엔티티 생성. AuditEntity 상속, Soft delete, Repository, Service까지 일관된 패턴으로 생성한다.
tools: Read, Glob, Grep, Bash, Write, Edit
---

# /chatbot-entity

chatbot 도메인의 새 엔티티와 연관 클래스를 생성한다.

## 사용법

```
/chatbot-entity [엔티티명] [--project=admin|api]
/chatbot-entity ChatbotIntent --project=admin
/chatbot-entity ChatbotScenario --project=api
```

## 실행 절차

1. `$ARGUMENTS`에서 엔티티명과 `--project` 플래그를 파악한다.
2. `--project`가 없으면 사용자에게 확인한다.
3. 대상 프로젝트의 패키지 루트를 확인한다.
   ```bash
   find recycle-{project}/src/main/java -name "AuditEntity.java"
   ```
4. `templates/Entity.java`를 기반으로 엔티티명에 맞게 치환하여 생성한다.
5. `templates/Repository.java`를 기반으로 Repository를 생성한다.
6. `templates/Service.java`를 기반으로 Service를 생성한다.
7. 생성 완료 후 체크리스트를 출력한다.

## 생성 파일 경로

```
recycle-{project}/src/main/java/app/recycle/domain/{featureName}/
├── {EntityName}.java
├── {EntityName}Repository.java
└── {EntityName}Service.java
```

패키지명 규칙: `app.recycle.domain.{featureName소문자}`  
featureName 예시: `ChatbotIntent` → 패키지 `chatbotintent`, 폴더 `chatbotintent`

## 엔티티 설계 규칙

- 반드시 `AuditEntity`를 상속한다
- `@SQLRestriction("is_deleted = false")` 적용 (소프트 삭제 자동 필터링)
- `@Table(name = "chatbot_{snake_case}")` 명시 (예: `chatbot_intent`)
- `@Comment` 로 모든 컬럼에 한글 설명 추가
- PK는 `@Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id`
- Enum 타입 컬럼은 `@Enumerated(EnumType.STRING)`으로 저장
- 소프트 삭제 메서드: `softDelete(String deletedBy)` 엔티티에 포함

## 출력 형식

```
✅ 엔티티 생성 완료: {EntityName}

생성된 파일:
  recycle-{project}/src/.../domain/{feature}/{EntityName}.java
  recycle-{project}/src/.../domain/{feature}/{EntityName}Repository.java
  recycle-{project}/src/.../domain/{feature}/{EntityName}Service.java

다음 단계:
  /esb:entity-gen {EntityName}    ← Admin CRUD 뼈대 생성 시
  /add-scenario "{시나리오명}"     ← 시나리오와 연결 시
```
