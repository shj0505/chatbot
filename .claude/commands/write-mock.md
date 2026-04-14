# /write-mock

> 시나리오별 Mock API Stub `@RestController` 생성 (`recycle-api/mock` 패키지 격리)

## 사용법

```
/write-mock [시나리오명]
/write-mock "주문 조회"
/write-mock "식단 조회" --type=B
/write-mock "배송일정 변경" --type=D
```

---

## 실행 절차

1. `$ARGUMENTS`에서 시나리오명과 `--type` 플래그(A/B/C/D)를 파악합니다.
2. `--type`이 없으면 시나리오명을 보고 가장 적합한 actionType을 추론합니다.
3. 기존 mock 파일 목록을 확인합니다.
   ```bash
   find recycle-api/src -path "*/mock/*.java" 2>/dev/null
   ```
4. 아래 **생성 규칙**에 따라 코드를 작성합니다.
5. 생성된 파일 경로와 호출 URL을 출력합니다.

---

## 생성 규칙

### 패키지 및 파일 경로

```
recycle-api/src/main/java/app/recycle/api/mock/
└── Mock{시나리오영문명}Controller.java
```

패키지 선언: `package app.recycle.api.mock;`

### 클래스 구조 템플릿

```java
@RestController
@RequestMapping("/mock")
public class Mock{Name}Controller {

    /**
     * {시나리오명} - {actionType} 유형
     * 호출: {HTTP Method} /mock/{path}
     */
    @{Mapping}("{path}")
    public ResponseEntity<?> {methodName}(...) {
        // 더미 데이터 반환
        return ResponseEntity.ok(Map.of(...));
    }
}
```

### actionType별 Mock 응답 패턴

**A — PASS_THROUGH**: Mock Stub 없음. AI 텍스트 직접 스트리밍.

**B — DATA_TRANSFORM**: GET 조회 API. 가공 전 원본 데이터 반환.
```java
@GetMapping("/diet")
public ResponseEntity<?> getDiet(@RequestParam String date) {
    return ResponseEntity.ok(Map.of(
        "date", date,
        "meals", List.of(
            Map.of("name", "그릴드 치킨 샐러드", "calories", 420, "category", "LUNCH"),
            Map.of("name", "현미밥", "calories", 280, "category", "DINNER")
        )
    ));
}
```

**C — AUTO_EXECUTE**: GET 조회 API. 목록/단건 즉시 반환.
```java
@GetMapping("/orders")
public ResponseEntity<?> getOrders(@RequestParam(defaultValue = "5") int size) {
    var orders = IntStream.range(0, size).mapToObj(i -> Map.of(
        "orderId", "ORD-202604" + String.format("%02d", i + 1),
        "menu", "그릴드 치킨 샐러드 외 " + (i + 1) + "건",
        "deliveryType", "정기배송",
        "deliveryDate", "2026-04-" + String.format("%02d", 14 + i),
        "status", "PREPARING"
    )).toList();
    return ResponseEntity.ok(Map.of("orders", orders, "total", orders.size()));
}
```

**D — CONFIRM_EXECUTE**: GET(현재 상태 조회) + POST(실행) 두 개 세트.
```java
@GetMapping("/delivery/schedule")
public ResponseEntity<?> getSchedule() {
    return ResponseEntity.ok(Map.of(
        "currentDate", "2026-04-14",
        "availableDates", List.of("2026-04-15", "2026-04-16", "2026-04-17")
    ));
}

@PostMapping("/delivery/change")
public ResponseEntity<?> changeDelivery(@RequestBody Map<String, Object> body) {
    return ResponseEntity.ok(Map.of(
        "success", true,
        "message", body.get("targetDate") + "로 배송일이 변경되었습니다."
    ));
}
```

### 실패 케이스 Stub 포함 원칙

D유형 POST에는 항상 실패 케이스 응답도 함께 작성한다.
```java
// 요청 파라미터에 "fail=true" 포함 시 실패 응답 반환 (테스트용)
if (Boolean.TRUE.equals(body.get("fail"))) {
    return ResponseEntity.status(500)
        .body(Map.of("success", false, "message", "배송일 변경에 실패했습니다."));
}
```

---

## Mock Stub 목록 (시나리오별 매핑)

| 시나리오 | Method | URL | actionType |
|----------|--------|-----|------------|
| 주문 조회 | GET | `/mock/orders` | C |
| 배송일정 조회 | GET | `/mock/delivery/schedule` | D |
| 배송일정 변경 | POST | `/mock/delivery/change` | D |
| 식단 조회 | GET | `/mock/diet` | B |
| 영양 정보 | GET | `/mock/diet/nutrition` | B |
| 포인트 조회 | GET | `/mock/points` | C |
| 쿠폰 등록 | POST | `/mock/coupon/apply` | D |
| 상담사 접수 | POST | `/mock/cs/submit` | 공통 |

---

## 출력 형식

생성 완료 후 출력:
```
✅ Mock Stub 생성 완료

파일: recycle-api/src/main/java/app/recycle/api/mock/Mock{Name}Controller.java
엔드포인트:
  GET  /mock/{path}   → {설명}
  POST /mock/{path}   → {설명} (D유형만)

테스트:
  curl http://localhost:8080/mock/{path}
```
