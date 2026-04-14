# Recycle Front

Spring Boot 기반 프론트엔드 웹 애플리케이션으로, Feature-based Layered Architecture를 적용하여 도메인별로 코드를 구성합니다. recycle-admin과 동일한 3계층 아키텍처를 공유하며, 사용자 대상 서비스를 제공합니다.

## 기술 스택

| 구분 | 기술 |
|------|------|
| Framework | Spring Boot 3.4.0 |
| Language | Java 17 |
| Build | Maven |
| Template Engine | Thymeleaf + Layout Dialect |
| Database | H2 (개발), MariaDB/MySQL (운영) |
| ORM | Spring Data JPA + QueryDSL 5.1.0 + MyBatis 3.0.3 |
| Security | Spring Security (폼 로그인, OAuth2, JWT, Remember-me) |
| API Documentation | SpringDoc OpenAPI (Swagger) |
| File Storage | Local |
| Frontend | Bootstrap 5.3.2, Bootstrap Icons, jQuery 3.6.0 |
| Rich Editor | TinyMCE 6.0.3 |
| Excel | Apache POI 5.2.5 |

## 프로젝트 구조

3계층 아키텍처 (`core` / `support` / `domain`)로 구성됩니다.

```
src/main/java/app/recycle/
├── RecycleFrontApplication.java        # 메인 애플리케이션
│
├── core/                               # 핵심 추상화 계층
│   ├── entity/                         # 공통 Entity (AuditEntity)
│   ├── enums/                          # 공통 Enum (AppType, FileUploadType, AcceptableFileType 등)
│   ├── exception/                      # 핵심 예외 정의
│   └── util/                           # 유틸리티 (CommonUtil, ExcelUtil)
│
├── domain/                             # 도메인 계층 (Feature-based 수직 슬라이스)
│   ├── article/                        # 게시글 (목록/상세/등록/수정 + 댓글)
│   ├── home/                           # 메인 페이지
│   ├── notice/                         # 공지사항 (목록/상세, 비로그인 공개)
│   ├── privilege/                      # 권한 관리
│   ├── role/                           # 역할 관리
│   ├── uicode/                         # UI 코드 (공통코드) 관리
│   ├── uri/                            # URI/메뉴 관리
│   └── user/                           # 사용자 관리 (회원가입, 정보수정)
│
└── support/                            # 인프라 지원 계층
    ├── config/                         # Spring 설정 (SecurityConfig, WebMvcConfig)
    ├── exception/                      # 글로벌 예외 처리
    ├── file/                           # 파일 업로드/다운로드 서비스
    ├── security/                       # Security 구현 (FrontDetailsService, OAuth2, JWT)
    └── web/                            # 웹 인프라 (FrontURIInterceptor, SearchRequest 등)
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

### 사용자 인증
- **폼 로그인**: 아이디/비밀번호 기반 인증
- **OAuth2 소셜 로그인**: 네이버, 카카오 연동
- **JWT 토큰**: API 인증 지원
- **Remember-me**: JDBC 토큰 (7일 유지)
- 로그인 실패 5회 → 계정 잠금
- 비밀번호 90일 만료 (7일 전 경고)
- 세션 1시간 타임아웃, 동시 접속 1개 제한

### 게시글 관리 (Article)
- 게시글 목록/상세 조회, 등록/수정
- 댓글 추가/삭제
- 파일 첨부 (대표 이미지 + 다건 파일) - ownerType/ownerId 기반
- 목록에서 썸네일 이미지 표시

### 공지사항 (Notice)
- 공지사항 목록/상세 조회 (비로그인 공개)
- 상단 고정, 게시 기간 설정
- 파일 첨부 - ownerType/ownerId 기반

### 사용자 관리 (User)
- 회원가입 (일반 + OAuth2 소셜)
- 내 정보 수정

### 동적 메뉴 시스템
- DB 기반 계층형 메뉴 (Uri 엔티티)
- `FrontURIInterceptor`가 뷰에 메뉴 데이터 주입

### 소프트 삭제
- 모든 엔티티가 `AuditEntity` 상속
- `isDeleted`, `deletedAt`, `deletedBy` 관리
- `@SQLRestriction("is_deleted = false")` 자동 필터링

### 다국어 지원 (i18n)
- 메시지 번들 기반 (한국어)
- `?lang=en` 파라미터로 언어 전환, 쿠키 저장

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
java -jar target/recycle-front-1.0.0.jar
```

### VM Options (IntelliJ Run Configuration)

로컬 개발 환경에서 IntelliJ IDEA Run Configuration의 VM Options에 아래 설정을 추가합니다.

```
-Dspring.profiles.active=local
-Dapp.initData.core=false
-Dspring.jpa.hibernate.ddl-auto=none
-Dfile.encoding=UTF-8
-Djava.net.preferIPv4Stack=true
-Dspring.jpa.properties.hibernate.show_sql=true
-Dlogging.level.org.hibernate.orm.jdbc.bind=info
-Dserver.port=8080
-Dserver.forward-headers-strategy=native
-Dlogging.level.org.springframework.security=DEBUG
-Dspring.datasource.url=jdbc:h2:~/h2/app-h2;AUTO_SERVER=TRUE
-Dspring.datasource.username=sa
-Dspring.datasource.password=
```

| 옵션 | 설명 |
|------|------|
| `app.initData.core=false` | 초기 데이터 생성 안 함 (admin에서 생성) |
| `ddl-auto=none` | 스키마 변경 안 함 (admin이 관리) |
| `server.port=8080` | Front 서버 포트 |
| `datasource.url` | H2 DB 공유 경로 (admin과 동일 DB 사용) |

> **주의**: front는 반드시 **admin을 먼저 실행**하여 DB 스키마와 초기 데이터를 생성한 후 실행해야 합니다.

### 접속 정보
- **URL**: http://localhost:8082
- **Swagger UI**: http://localhost:8082/swagger-ui.html
- **H2 Console**: http://localhost:8082/h2-console

## 설정

### application.yml 주요 설정

```yaml
# 데이터베이스
spring:
  datasource:
    url: jdbc:h2:~/recycle-front/h2/app-h2;AUTO_SERVER=TRUE

# 서버 포트
server:
  port: 8082

# 파일 업로드 경로
path:
  upload:
    public: ${user.home}/recycle-front/upload/public
    tmpdir: ${user.home}/recycle-front/upload/tmpdir

# 프론트엔드 설정
app:
  front:
    password:
      validity:
        period:
          days: 90        # 비밀번호 유효기간
    auth:
      fail:
        permit: 5         # 로그인 실패 허용 횟수
    session:
      validity:
        period:
          seconds: 3600   # 세션 유효시간
      maximum:
        num: 1            # 최대 동시 세션 수
```

### OAuth2 소셜 로그인 설정

```yaml
spring:
  security:
    oauth2:
      client:
        registration:
          naver:
            client-id: {NAVER_CLIENT_ID}
            client-secret: {NAVER_CLIENT_SECRET}
            redirect-uri: http://localhost:8082/login/oauth2/code/naver
          kakao:
            client-id: {KAKAO_CLIENT_ID}
            client-secret: {KAKAO_CLIENT_SECRET}
            redirect-uri: http://localhost:8082/login/oauth2/code/kakao
```

## API 엔드포인트

| 도메인 | REST API | Web | 설명 |
|--------|----------|-----|------|
| Article | `/api/board/articles/**` | `/board/articles/**` | 게시글 조회/등록/수정 + 댓글 |
| Notice | `/api/board/notices/**` | `/board/notices/**` | 공지사항 조회 (공개) |
| User | `/api/users/**` | `/user/**` | 회원가입, 정보수정 |
| File | `/api/file/**` | - | 파일 업로드/삭제 |
| EditorImage | `/api/front/editorImage/upload` | - | 에디터 이미지 업로드 |
| Download | `/content-disposition/attachment/{id}` | - | 파일 다운로드 |

### 파일 업로드 아키텍처

파일은 `UploadFile` 엔티티에서 `ownerType`/`ownerId` 필드로 소유자를 관리합니다 (도메인별 매핑 테이블 불필요).

**업로드 흐름 (2단계)**:
1. 파일 선택 시 → JS가 `POST /api/file/create`로 즉시 업로드 → `UploadFile` 생성 (ownerType/ownerId = null)
2. 폼 저장 시 → `fileMappingId` (파일 ID 목록)와 함께 전송 → `FileService.syncFiles()`가 소유자 연결

**수정 시 파일 동기화**: `syncFiles()`가 현재 연결된 파일과 새 목록을 비교하여 추가/삭제를 자동 처리

| 항목 | API | 설명 |
|------|-----|------|
| 파일 업로드 | `POST /api/file/create` | `@RequestPart("reqVO")` + `@RequestPart("file")` |
| 에디터 이미지 | `POST /api/front/editorImage/upload` | `@RequestParam("editorImage")`, EDITOR_IMAGE 타입 고정 |
| 파일 다운로드 | `GET /content-disposition/attachment/{fileId}` | Content-Disposition: attachment |
| 인라인 리소스 | `GET /content-disposition/inline/**` | WebMvcConfig 리소스 핸들러 |

### Security 공개 URL

| URL 패턴 | 설명 |
|----------|------|
| `/`, `/login`, `/logout`, `/error/**` | 기본 페이지 |
| `/user/register` | 회원가입 |
| `/board/notices`, `/board/notices/**` | 공지사항 페이지 |
| `/api/board/notices`, `/api/board/notices/**` | 공지사항 API |
| `/content-disposition/**` | 파일 인라인/다운로드 |
| `/static/**`, `/webjars/**` | 정적 리소스 |

## 리소스 구조

```
src/main/resources/
├── application.yml              # 메인 설정
├── templates/                   # Thymeleaf 템플릿
│   ├── layout/                  # 레이아웃 (layout, layout-login, layout-error, layout-home)
│   ├── common/                  # 공통 컴포넌트 (components, list-components)
│   ├── article/                 # 게시글 페이지 (목록, 상세, 등록, 수정)
│   ├── notice/                  # 공지사항 페이지 (목록, 상세)
│   ├── user/                    # 사용자 페이지 (회원가입, 정보수정)
│   ├── board/                   # 기타 게시판 (FAQ, 예제)
│   ├── security/                # 로그인 페이지
│   └── error/                   # 에러 페이지 (404, 500)
├── static/                      # 정적 리소스
│   ├── js/                      # ajaxUtil.js, commonUtil.js
│   └── library/                 # jQuery, TinyMCE, Flatpickr, jsRender 등
├── messages/                    # 다국어 메시지 번들
│   ├── message.properties       # 한국어
│   ├── exception.properties     # 예외 메시지
│   ├── validation.properties    # 유효성 검사 메시지
│   └── uri.properties           # URI/메뉴 라벨
└── mappers/                     # MyBatis 매퍼 XML
```

## admin과의 차이점

| 항목 | recycle-admin | recycle-front |
|------|--------------|---------------|
| 포트 | 8081 | 8082 |
| 대상 | 관리자 | 일반 사용자 |
| 인증 | 폼 로그인 | 폼 로그인 + OAuth2 + JWT |
| DataInitializer | 있음 (URI 메뉴 자동 생성) | 없음 |
| 에디터 이미지 URL | `/api/editorImage/upload` | `/api/front/editorImage/upload` |
| RBAC 3단계 | Privilege → Role → URI | 단순 역할 기반 |
| 공지사항 | CRUD | 읽기 전용 (비로그인 공개) |
| 게시글 | CRUD + 엑셀 + 정렬 | CRUD + 댓글 |
| 파일 소유권 | ownerType/ownerId | ownerType/ownerId (동일) |
| H2 DB 경로 | `~/recycle-admin/h2/` | `~/recycle-front/h2/` |
| 파일 업로드 경로 | `~/recycle-admin/upload/` | `~/recycle-front/upload/` |

## 설계 패턴

| 패턴 | 적용 |
|------|------|
| Feature-based Layered Architecture | 전체 패키지 구조 (core/support/domain) |
| Repository Pattern | Spring Data JPA + JpaSpecificationExecutor |
| Dual Controller Pattern | REST API + Web 뷰 분리 |
| Soft Delete Pattern | AuditEntity 기반 논리 삭제 |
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

```
src/main/java/app/recycle/domain/product/
├── Product.java
├── ProductRepository.java
├── ProductService.java
├── ProductController.java
├── ProductWebController.java
└── dto/
    ├── ProductSaveCommand.java
    └── ProductSearchRequest.java   # 검색 조건이 있는 경우
```

> **파일 첨부**: 별도의 매핑 Entity 없이 `UploadFile.ownerType`/`ownerId` 필드로 소유자를 관리합니다. Controller에서 저장 후 `FileService.syncFiles("PRODUCT", product.getId(), fileMappingId)`를 호출하면 됩니다.

### Step 2. Thymeleaf 템플릿 생성 (`templates/{feature}/`)

| 파일 | 설명 | 참고 |
|------|------|------|
| `products.html` | 목록 페이지 (테이블 + 페이징 + 검색) | `article/articles.html` 참고 |
| `products/create.html` | 등록 폼 페이지 | `article/articles/create.html` 참고 |
| `products/{id}.html` | 상세 페이지 | `article/articles/{id}.html` 참고 |

> **레이아웃**: 모든 페이지는 `layout/layout`을 상속하며, `content` 블록에 본문을 작성합니다.

### Step 3. Security 설정 (필요 시)

공개 접근이 필요한 페이지는 `SecurityConfig.java`의 `authorizeHttpRequests`에 `permitAll()` 규칙을 추가합니다.

```java
.requestMatchers("/products", "/products/**").permitAll()
.requestMatchers("/api/products", "/api/products/**").permitAll()
```

> **참고**: admin과 달리 front에는 DataInitializer가 없습니다. 메뉴/URI 등록은 admin에서 관리합니다.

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
| 10 | Security 설정 (선택) | `support/config/SecurityConfig.java` |

## 라이선스

Private Project

## 변경 이력

### v1.0.1 (2026-02-08)
- admin에서 작업한 구조 변경 사항 적용
  - 파일-도메인 관계를 ownerType/ownerId 기반으로 변경 (매핑 테이블 제거)
  - `ArticleUploadFile`, `NoticeUploadFile`, `UserUploadFile` 매핑 엔티티 삭제
  - `UploadFile`에 `ownerType`/`ownerId` 필드 추가
  - `FileService.syncFiles()`: 저장/수정 시 파일 연결/해제 자동 처리
- 파일 업로드 API를 원본(recycle-2-main) 호환으로 수정
  - `POST /api/file/create` (`@RequestPart` 방식)
  - 에디터 이미지 업로드 컨트롤러 추가 (`/api/front/editorImage/upload`)
  - 파일 다운로드 컨트롤러 추가 (`/content-disposition/attachment/{id}`)
  - FileService: 상대경로 저장 + 날짜 기반 디렉토리 (`subPath/yyyyMM`)
  - FileResponse: `referURL`, `attachmentURL` 필드 추가
- 도메인별 템플릿 디렉토리 분리 (`board/` → `article/`, `notice/`)
- QueryDSL apt-maven-plugin 중복 생성 이슈 수정
- ArticleController/NoticeController에 FileService 연동 (썸네일, 파일 목록)
- Security에 `/content-disposition/**` permitAll 추가

### v1.0.0 (2026-02-08)
- 초기 버전 (recycle-2-main front를 Feature-based Layered Architecture로 재구성)
