# Recycle API

Spring Boot 기반 REST API 서버로, recycle-admin/recycle-front와 동일한 Feature-based Layered Architecture(core/support/domain)를 적용합니다.

## 기술 스택

| 구분 | 기술 |
|------|------|
| Framework | Spring Boot 3.4.0 |
| Language | Java 17 |
| Build | Maven |
| Database | H2 (개발), MariaDB/MySQL (운영) |
| ORM | Spring Data JPA + QueryDSL 5.1.0 + MyBatis 3.0.3 |
| Security | Spring Security + JWT |
| API Documentation | SpringDoc OpenAPI (Swagger) |
| File Storage | Local / AWS S3 |

## 프로젝트 구조

```
src/main/java/app/recycle/
├── RecycleApiApplication.java
├── core/                    # 핵심 추상화 계층
├── domain/                  # 도메인 계층
│   ├── admin/
│   ├── operationlog/
│   ├── privilege/
│   ├── role/
│   ├── uicode/
│   ├── uri/
│   └── user/
└── support/                 # 인프라 지원 계층
```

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
java -jar target/recycle-api-1.0.0.jar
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
-Dserver.port=8082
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
| `server.port=8082` | API 서버 포트 |
| `datasource.url` | H2 DB 공유 경로 (admin과 동일 DB 사용) |

> **주의**: api는 반드시 **admin을 먼저 실행**하여 DB 스키마와 초기 데이터를 생성한 후 실행해야 합니다.

### 접속 정보
- **URL**: http://localhost:8082
- **Swagger UI**: http://localhost:8082/swagger-ui.html

## 멀티 프로젝트 실행 순서

| 순서 | 프로젝트 | 포트 | 역할 |
|------|----------|------|------|
| 1 | recycle-admin | 8081 | DB 스키마 생성 + 초기 데이터 (initData.core=true, ddl-auto=create-drop) |
| 2 | recycle-front | 8080 | 사용자 웹 (initData.core=false, ddl-auto=none) |
| 3 | recycle-api | 8082 | REST API (initData.core=false, ddl-auto=none) |

> 3개 프로젝트는 동일한 H2 DB(`~/h2/app-h2`)를 공유합니다. admin이 스키마와 초기 데이터를 관리합니다.

## 라이선스

Private Project
