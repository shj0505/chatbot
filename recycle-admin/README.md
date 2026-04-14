# Recycle Admin

Spring Boot 기반 관리자 웹 애플리케이션으로, Feature-based Layered Architecture를 적용하여 도메인별로 코드를 구성합니다.

## 기술 스택

| 구분 | 기술 |
|------|------|
| Framework | Spring Boot 3.4.0 |
| Language | Java 17 |
| Build | Maven |
| Template Engine | Thymeleaf + Layout Dialect |
| Database | H2 (개발), MariaDB/MySQL (운영) |
| ORM | Spring Data JPA + QueryDSL 5.1.0 + MyBatis 3.0.3 |
| Security | Spring Security (폼 로그인, Remember-me, 세션 관리) |
| API Documentation | SpringDoc OpenAPI (Swagger) |
| File Storage | Local / AWS S3 (Spring Cloud AWS 3.2.0) |
| Frontend | Bootstrap 5.3.2, Bootstrap Icons |
| Excel | Apache POI 5.2.5 |
| Cache | Spring Cache |

## 프로젝트 구조

3계층 아키텍처 (`core` / `support` / `domain`)로 구성됩니다.

```
src/main/java/app/recycle/
├── RecycleAdminApplication.java       # 메인 애플리케이션
│
├── core/                              # 핵심 추상화 계층
│   ├── entity/                        # 공통 Entity (AuditEntity)
│   ├── enums/                         # 공통 Enum (AppType, FileStorageType 등)
│   ├── exception/                     # 핵심 예외 정의
│   ├── security/                      # Security 추상 설정 (AbstractSecurityConfig)
│   └── util/                          # 유틸리티
│
├── domain/                            # 도메인 계층 (Feature-based 수직 슬라이스)
│   ├── admin/                         # 관리자 관리
│   ├── apiclient/                     # API Client 관리
│   ├── article/                       # 게시글 관리
│   ├── home/                          # 대시보드
│   ├── notice/                        # 공지사항 관리
│   ├── operationlog/                  # 운영 로그
│   ├── privilege/                     # 권한 관리
│   ├── role/                          # 역할 관리
│   ├── uicode/                        # UI 코드 (공통코드) 관리
│   ├── uri/                           # URI/메뉴 관리
│   └── user/                          # 프론트 사용자 관리
│
└── support/                           # 인프라 지원 계층
    ├── aop/                           # AOP (역할 변경 감사 로깅)
    ├── config/                        # Spring 설정 (DataInitializer, WebMvc 등)
    ├── exception/                     # 글로벌 예외 처리
    ├── file/                          # 파일 업로드/다운로드 서비스
    ├── security/                      # Security 구현 (AdminDetailsService, 이벤트 리스너)
    └── web/                           # 웹 인프라 (Interceptor, SearchRequest 등)
```

### 도메인 패키지 내부 구조

각 도메인 패키지는 완전한 수직 슬라이스로 구성됩니다:

```
domain/{feature}/
├── {Feature}.java              # Entity
├── {Feature}Repository.java    # Repository (JPA + Specification)
├── {Feature}Service.java       # Service (비즈니스 로직)
├── {Feature}Controller.java    # REST API Controller (/api/**)
├── {Feature}WebController.java # Web Controller (Thymeleaf 뷰)
└── dto/                        # Request/Response DTO
```

## 주요 기능

### 듀얼 컨트롤러 패턴
- `*Controller.java` → REST API (`/api/**`) - AJAX JSON 응답
- `*WebController.java` → 웹 페이지 - Thymeleaf 뷰 반환
- 동일한 Service 계층 공유

### 권한 관리 (RBAC 3단계)
- **Privilege (권한)**: 원자적 권한 (예: ADMIN_API, ADMIN_ACCESS)
- **Role (역할)**: 권한 그룹 (예: ROLE_SUPER, ROLE_MANAGER, ROLE_STAFF)
- **URI**: 메뉴/URL별 역할 기반 접근 제어

### 관리자 관리
- 관리자 계정 CRUD
- 로그인 실패 5회 → 계정 잠금
- 비밀번호 90일 만료 (7일 전 경고)
- 세션 1시간 타임아웃, 동시 접속 1개 제한
- Remember-me JDBC 토큰 (7일 유지)

### 게시글 관리 (Article)
- 게시글 CRUD, 댓글 기능
- 파일 첨부 (대표 이미지 + 다건 파일) - ownerType/ownerId 기반
- 정렬 순서 변경 (Drag & Drop)
- 엑셀 다운로드

### 공지사항 관리 (Notice)
- 공지사항 CRUD
- 상단 고정, 게시 기간 설정
- 공개/비공개 설정
- 파일 첨부 - ownerType/ownerId 기반

### 동적 메뉴 시스템
- DB 기반 계층형 메뉴 (Uri 엔티티)
- `AdminURIInterceptor`가 뷰에 메뉴 데이터 주입
- 역할 기반 메뉴 가시성 제어
- 자동 Breadcrumb 생성

### 소프트 삭제
- 모든 엔티티가 `AuditEntity` 상속
- `isDeleted`, `deletedAt`, `deletedBy` 관리
- `@SQLRestriction("is_deleted = false")` 자동 필터링

### AOP 감사 로깅
- `RoleUpdateAspect`가 관리자 역할 변경 시 `OperationLog` 자동 기록
- 수행자, 대상, 변경 전/후 역할, IP 주소 기록

### SEO / Schema.org
- URI 엔티티에 Open Graph 메타데이터 (`ogTitle`, `ogDesc`, `ogKeywords`, `ogImage`)
- Schema.org 구조화 데이터 (`schemaType`, `schemaData` JSON-LD)

### 다국어 지원 (i18n)
- 메시지 번들 기반 (한국어/영어)
- `?lang=en` 파라미터로 언어 전환, 쿠키 저장

### UI/UX
- 라이트/다크 모드 지원
- 반응형 사이드바 네비게이션
- 테이블 + 사이드 폼 레이아웃 (설정 페이지)
- AJAX 기반 실시간 데이터 처리

## 실행 방법

### 요구사항
- JDK 17+
- Maven 3.8+

### 로컬 실행

```bash
# 프로젝트 빌드
mvn clean package

# 애플리케이션 실행
mvn spring-boot:run

# 또는 JAR 직접 실행
java -jar target/recycle-admin-1.0.0.jar
```

### VM Options (IntelliJ Run Configuration)

로컬 개발 환경에서 IntelliJ IDEA Run Configuration의 VM Options에 아래 설정을 추가합니다.

```
-Dspring.profiles.active=local
-Dapp.initData.core=true
-Dspring.jpa.hibernate.ddl-auto=create-drop
-Dfile.encoding=UTF-8
-Djava.net.preferIPv4Stack=true
-Dspring.jpa.properties.hibernate.show_sql=true
-Dlogging.level.org.hibernate.orm.jdbc.bind=info
-Dserver.port=8081
-Dserver.forward-headers-strategy=native
-Dlogging.level.org.springframework.security=DEBUG
-Dspring.datasource.url=jdbc:h2:~/h2/app-h2;AUTO_SERVER=TRUE
-Dspring.datasource.username=sa
-Dspring.datasource.password=
```

| 옵션 | 설명 |
|------|------|
| `app.initData.core=true` | 최초 실행 시 URI/메뉴, 역할, 권한 등 초기 데이터 자동 생성 |
| `ddl-auto=create-drop` | 앱 시작 시 스키마 재생성 (개발용) |
| `server.port=8081` | Admin 서버 포트 |
| `datasource.url` | H2 DB 공유 경로 (3개 프로젝트 공용) |

> **주의**: `app.initData.core=true`와 `ddl-auto=create-drop`은 **admin에서만** 사용합니다. front/api는 admin이 생성한 DB를 공유합니다.

### 접속 정보
- **URL**: http://localhost:8081
- **Swagger UI**: http://localhost:8081/swagger-ui.html
- **H2 Console**: http://localhost:8081/h2-console

### 기본 계정

| 계정 | 비밀번호 | 역할 |
|------|----------|------|
| `recycle-super` | `recycle1@#$` | ROLE_SUPER |
| `recycle-manager` | `manager1@#$` | ROLE_MANAGER |
| `recycle-staff` | `staff1@#$` | ROLE_STAFF |

## 설정

### application.yml 주요 설정

```yaml
# 데이터베이스
spring:
  datasource:
    url: jdbc:h2:~/recycle-admin/h2/app-h2;AUTO_SERVER=TRUE

# 서버 포트
server:
  port: 8081

# 파일 업로드 경로
path:
  upload:
    public: ${user.home}/recycle-admin/upload/public
    tmpdir: ${user.home}/recycle-admin/upload/tmpdir

# 관리자 설정
app:
  admin:
    password:
      validity:
        period:
          days: 90        # 비밀번호 유효기간
          warning-days: 7 # 만료 경고 기간
    auth:
      fail:
        permit: 5         # 로그인 실패 허용 횟수
    session:
      validity:
        period:
          seconds: 3600   # 세션 유효시간
      max: 1              # 최대 동시 세션 수
```

### 프로파일
- `local`: 로컬 개발 환경 (H2 데이터베이스)
- `dev`: 개발 서버 환경
- `prod`: 운영 환경 (MariaDB/MySQL)

## API 엔드포인트

| 도메인 | REST API | Web | 설명 |
|--------|----------|-----|------|
| Admin | `/api/settings/admins/**` | `/settings/admins/**` | 관리자 CRUD |
| Role | `/api/settings/adminRoles/**` | `/settings/adminRoles` | 역할 CRUD |
| Privilege | `/api/settings/adminPrivilege/**` | `/settings/adminPrivilege` | 권한 CRUD |
| URI | `/api/settings/uri/**` | `/settings/uri/**` | URI/메뉴 CRUD |
| UICode | `/api/settings/uicode/**` | `/settings/uicode` | UI 코드 CRUD |
| API Client | `/api/settings/apiclients/**` | `/settings/apiclients/**` | API Client 관리 |
| Article | `/api/board/articles/**` | `/board/articles/**` | 게시글 CRUD |
| Notice | `/api/board/notices/**` | `/board/notices/**` | 공지사항 CRUD |
| File | `/api/file/**` | - | 파일 업로드/삭제 |
| EditorImage | `/api/editorImage/upload` | - | 에디터 이미지 업로드 |
| Download | `/content-disposition/attachment/{id}` | - | 파일 다운로드 |
| OperationLog | - | `/analysis/operationlog/**` | 운영 로그 조회 |

### 파일 업로드 아키텍처

파일은 `UploadFile` 엔티티에서 `ownerType`/`ownerId` 필드로 소유자를 관리합니다 (도메인별 매핑 테이블 불필요).

**업로드 흐름 (2단계)**:
1. 파일 선택 시 → JS가 `POST /api/file/create`로 즉시 업로드 → `UploadFile` 생성 (ownerType/ownerId = null)
2. 폼 저장 시 → `fileMappingId` (파일 ID 목록)와 함께 전송 → `FileService.syncFiles()`가 소유자 연결

**수정 시 파일 동기화**: `syncFiles()`가 현재 연결된 파일과 새 목록을 비교하여 추가/삭제를 자동 처리

| 항목 | API | 설명 |
|------|-----|------|
| 파일 업로드 | `POST /api/file/create` | `@RequestPart("reqVO")` + `@RequestPart("file")` |
| 에디터 이미지 | `POST /api/editorImage/upload` | `@RequestParam("editorImage")`, EDITOR_IMAGE 타입 고정 |
| 파일 다운로드 | `GET /content-disposition/attachment/{fileId}` | Content-Disposition: attachment |
| 인라인 리소스 | `GET /content-disposition/inline/**` | WebMvcConfig 리소스 핸들러 |

## 리소스 구조

```
src/main/resources/
├── application.yml              # 메인 설정
├── templates/                   # Thymeleaf 템플릿
│   ├── layout/                  # 레이아웃 (layout, layout-login, layout-error, layout-home)
│   ├── common/                  # 공통 컴포넌트 (header, sidebar, footer)
│   ├── admin/                   # 관리자 페이지
│   ├── article/                 # 게시글 페이지
│   ├── notice/                  # 공지사항 페이지
│   ├── privilege/               # 권한 관리 페이지
│   ├── adminRole/               # 관리자 역할 페이지
│   ├── uri/                     # URI 관리 페이지
│   ├── uiCode/                  # UI 코드 페이지
│   ├── security/                # 로그인 페이지
│   └── error/                   # 에러 페이지 (403, 404, 500)
├── static/                      # 정적 리소스
│   ├── css/admin-classic.css    # 커스텀 스타일 (다크모드 포함)
│   └── js/                      # ajaxUtil.js, commonUtil.js, uiUtil.js
├── messages/                    # 다국어 메시지 번들
│   ├── message.properties       # 한국어
│   ├── message_en.properties    # 영어
│   ├── exception.properties     # 예외 메시지
│   ├── validation.properties    # 유효성 검사 메시지
│   ├── operation.properties     # 운영 로그 메시지
│   └── uri.properties           # URI/메뉴 라벨
└── mappers/                     # MyBatis 매퍼 XML
```

## 설계 패턴

| 패턴 | 적용 |
|------|------|
| Feature-based Layered Architecture | 전체 패키지 구조 (core/support/domain) |
| Repository Pattern | Spring Data JPA + JpaSpecificationExecutor |
| Dual Controller Pattern | REST API + Web 뷰 분리 |
| Soft Delete Pattern | AuditEntity 기반 논리 삭제 |
| Template Method Pattern | AbstractSecurityConfig |
| AOP | 역할 변경 감사 로깅 (RoleUpdateAspect) |
| Strategy Pattern | 파일 스토리지 (Local / AWS S3) |
| Generic Ownership | 파일 소유권 (UploadFile.ownerType/ownerId) |

## 새 기능 (도메인) 추가 가이드

새로운 도메인(예: `product`)을 추가할 때 생성/수정해야 하는 파일 목록입니다.

### Step 1. Java 파일 생성 (`domain/{feature}/`)

| 파일 | 설명 | 필수 |
|------|------|------|
| `Product.java` | Entity (`AuditEntity` 상속, `@SQLRestriction("is_deleted = false")`) | O |
| `ProductRepository.java` | Repository (`JpaRepository` + `JpaSpecificationExecutor`) | O |
| `ProductService.java` | Service (비즈니스 로직, `@Transactional`) | O |
| `ProductController.java` | REST API Controller (`/api/products/**`) - AJAX JSON 응답 | O |
| `ProductWebController.java` | Web Controller (`/products/**`) - Thymeleaf 뷰 반환 | O |
| `dto/ProductSaveCommand.java` | 저장/수정용 커맨드 DTO | O |
| `dto/ProductSearchRequest.java` | 검색 조건 DTO (Specification 빌드용) | 검색 시 |
| `dto/ProductResponse.java` | 응답 DTO | 필요 시 |
```
src/main/java/app/recycle/domain/product/
├── Product.java
├── ProductRepository.java
├── ProductService.java
├── ProductController.java
├── ProductWebController.java
└── dto/
    ├── ProductSaveCommand.java
    ├── ProductSearchRequest.java   # 검색 조건이 있는 경우
    └── ProductResponse.java        # 필요 시
```

> **파일 첨부**: 별도의 매핑 Entity 없이 `UploadFile.ownerType`/`ownerId` 필드로 소유자를 관리합니다. Controller에서 저장 후 `FileService.syncFiles("PRODUCT", product.getId(), fileMappingId)`를 호출하면 됩니다.

### Step 2. Thymeleaf 템플릿 생성 (`templates/{feature}/`)

| 파일 | 설명 | 참고 |
|------|------|------|
| `products.html` | 목록 페이지 (테이블 + 페이징 + 검색) | `article/articles.html` 참고 |
| `products/create.html` | 등록 폼 페이지 | `article/articles/create.html` 참고 |
| `products/{id}.html` | 상세/수정 폼 페이지 | `article/articles/{id}.html` 참고 |

> **레이아웃**: 모든 페이지는 `layout/layout` 을 상속하며, `content` 블록에 본문을 작성합니다.
>
> **설정형 페이지** (Role, Privilege, UICode 등): 목록 + 사이드 폼이 하나의 페이지에 있는 레이아웃을 사용합니다. `adminRole/adminRoles.html` 참고.

### Step 3. 메뉴/URI 등록 (`DataInitializer.java`)

[DataInitializer.java](src/main/java/app/recycle/support/config/DataInitializer.java)의 `initUriAdmin()` 메서드에 URI 상수 및 `appendURI()` 호출을 추가합니다.

```java
// 상수 정의
final String ADMIN_PRODUCT = "uri.admin.product";
final String ADMIN_PRODUCT_CREATE = "uri.admin.product.create";
final String ADMIN_PRODUCT_UPDATE = "uri.admin.product.update.{{pathVar}}";

// 메뉴 등록 (1depth 메뉴로 추가)
appendURI(ADMIN_PRODUCT, ADMIN, order++, "상품 관리", "/products", true, Set.of("ROLE_SUPER", "ROLE_MANAGER"));
appendURI(ADMIN_PRODUCT_CREATE, ADMIN_PRODUCT, order++, "상품 등록", "/products/create", false, Set.of("ROLE_SUPER", "ROLE_MANAGER"));
appendURI(ADMIN_PRODUCT_UPDATE, ADMIN_PRODUCT, order++, "상품 수정", "/products/{{pathVar}}", false, Set.of("ROLE_SUPER", "ROLE_MANAGER"));
```

| 파라미터 | 설명 |
|----------|------|
| `id` | URI 고유 식별자 (메시지 키로도 사용) |
| `parentId` | 부모 URI ID (`ADMIN` = 1depth, 다른 메뉴의 하위 = 2depth 이상) |
| `orderNo` | 정렬 순서 |
| `text` | 메뉴 표시 텍스트 (fallback) |
| `uri` | 실제 URL 경로 |
| `showOnNavi` | 사이드바 메뉴에 표시 여부 (`true`=메뉴, `false`=하위 액션) |
| `roleIds` | 접근 가능한 역할 Set |

### Step 4. 메시지 프로퍼티 추가 (`uri.properties`)

[uri.properties](src/main/resources/messages/uri.properties)에 Breadcrumb/메뉴에 표시될 라벨을 추가합니다. 키는 DataInitializer의 URI ID와 동일합니다.

```properties
uri.admin.product=상품 관리
uri.admin.product.create=상품 등록
uri.admin.product.update.{{pathVar}}=상품 수정
```

### Step 5. 검색 필드 추가 (필요 시)

도메인 고유 검색 조건이 있는 경우 [SearchRequest.java](src/main/java/app/recycle/support/web/SearchRequest.java)에 필드를 추가합니다.

```java
// product 검색
private String searchCategory;
private String searchStatus;
```

### Step 6. H2 데이터베이스 초기화 (개발 환경)

URI 메뉴 데이터는 최초 1회만 생성됩니다. 새 메뉴를 추가한 경우:

1. 앱 중지
2. H2 DB 파일 삭제: `~/recycle-admin/h2/app-h2.mv.db`
3. 앱 재시작 → DataInitializer가 새 URI 구조로 재생성

### 전체 체크리스트

| # | 작업 | 파일 |
|---|------|------|
| 1 | Entity 생성 | `domain/product/Product.java` |
| 2 | Repository 생성 | `domain/product/ProductRepository.java` |
| 3 | Service 생성 | `domain/product/ProductService.java` |
| 4 | DTO 생성 | `domain/product/dto/ProductSaveCommand.java` 등 |
| 5 | REST Controller 생성 | `domain/product/ProductController.java` |
| 6 | Web Controller 생성 | `domain/product/ProductWebController.java` |
| 7 | 목록 템플릿 생성 | `templates/product/products.html` |
| 8 | 등록 템플릿 생성 | `templates/product/products/create.html` |
| 9 | 상세 템플릿 생성 | `templates/product/products/{id}.html` |
| 10 | 메뉴 등록 | `support/config/DataInitializer.java` |
| 11 | 메뉴 라벨 추가 | `resources/messages/uri.properties` |
| 12 | 검색 필드 추가 (선택) | `support/web/SearchRequest.java` |
| 13 | H2 DB 초기화 | `~/recycle-admin/h2/app-h2.mv.db` 삭제 후 재시작 |

## 라이선스

Private Project

## 변경 이력

### v1.0.3 (2026-02-08)
- 파일 업로드 API를 원본(recycle-2-main) 호환으로 수정 (URL, 파라미터, 응답 필드)
- 파일-도메인 관계를 ownerType/ownerId 기반으로 변경 (매핑 테이블 제거)
  - `ArticleUploadFile`, `NoticeUploadFile` 매핑 엔티티 삭제
  - `UploadFile`에 `ownerType`/`ownerId` 필드 추가
  - `FileService.syncFiles()`: 저장/수정 시 파일 연결/해제 자동 처리
- 에디터 이미지 업로드 컨트롤러 추가 (`/api/editorImage/upload`)
- 파일 다운로드 컨트롤러 추가 (`/content-disposition/attachment/{id}`)
- FileService: 상대경로 저장 + 날짜 기반 디렉토리 (`subPath/yyyyMM`)
- FileResponse: `referURL`, `attachmentURL` 필드 추가

### v1.0.2 (2026-02-08)
- Article, Notice URI를 `/board` 하위로 복원 (`/board/articles`, `/board/notices`)
- `게시판` 부모 메뉴 추가
- 새 기능 추가 가이드 작성

### v1.0.1 (2026-02-08)
- 미사용 FAQ, secArticles 템플릿 및 FaqCategoryType 삭제
- 도메인별 템플릿 디렉토리 분리 (`templates/article/`, `templates/notice/`)
- QueryDSL apt-maven-plugin 중복 생성 이슈 수정
- README 전면 업데이트

### v1.0.0 (2026-02-02)
- 초기 버전
- Feature-based Layered Architecture 적용
- 설정 페이지 테이블 + 사이드 폼 레이아웃 전환
- 다크 모드 지원
