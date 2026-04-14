# Search/Filter Pattern

## Overview

Standard pattern for applying search criteria and filtering to list queries.
Uses JPA Specification for dynamic query building (no QueryDSL required).

## Applicable To

- Lists requiring keyword search
- Multi-condition filtering (status, category, date, etc.)
- Lists requiring sort options

## File Structure

```
domain/{domain}/
├── {Domain}Repository.java          # JPA Repository + JpaSpecificationExecutor
└── dto/
    └── {Domain}SearchRequest.java   # Search criteria DTO
```

## Implementation Pattern

### 1. SearchRequest DTO

```java
@Data
public class {Domain}SearchRequest {

    // Keyword search (title, content)
    private String keyword;

    // Status filter
    private {Domain}Status status;

    // Category filter
    private String category;

    // Date range
    private LocalDate startDate;
    private LocalDate endDate;

    // Author filter (for Admin)
    private String createdBy;
}
```

### 2. Repository with JpaSpecificationExecutor

```java
public interface {Domain}Repository
        extends JpaRepository<{Domain}, Long>, JpaSpecificationExecutor<{Domain}> {

    // Simple queries via method names
    Optional<{Domain}> findByIdAndIsDeletedFalse(Long id);

    // Soft Delete (batch)
    @Modifying
    @Query("UPDATE {Domain} e SET e.isDeleted = true, e.deletedAt = CURRENT_TIMESTAMP, e.deletedBy = :deletedBy WHERE e.id IN (:ids)")
    void softDeleteAll(@Param("deletedBy") String deletedBy, @Param("ids") List<Long> ids);

    // Statistics
    long countByStatus({Domain}Status status);
}
```

### 3. Specification Builder (in Service or Controller)

```java
// Build Specification dynamically
Specification<{Domain}> spec = Specification.where(null);

// Keyword search (title OR content)
if (StringUtils.hasText(request.getKeyword())) {
    String keyword = "%" + request.getKeyword() + "%";
    spec = spec.and((root, query, cb) ->
        cb.or(
            cb.like(root.get("title"), keyword),
            cb.like(root.get("content"), keyword)
        ));
}

// Status filter
if (request.getStatus() != null) {
    spec = spec.and((root, query, cb) ->
        cb.equal(root.get("status"), request.getStatus()));
}

// Category filter
if (StringUtils.hasText(request.getCategory())) {
    spec = spec.and((root, query, cb) ->
        cb.equal(root.get("category"), request.getCategory()));
}

// Date range filter
if (request.getStartDate() != null) {
    spec = spec.and((root, query, cb) ->
        cb.greaterThanOrEqualTo(root.get("createdAt"), request.getStartDate().atStartOfDay()));
}
if (request.getEndDate() != null) {
    spec = spec.and((root, query, cb) ->
        cb.lessThan(root.get("createdAt"), request.getEndDate().plusDays(1).atStartOfDay()));
}

// Author filter
if (StringUtils.hasText(request.getCreatedBy())) {
    String value = "%" + request.getCreatedBy() + "%";
    spec = spec.and((root, query, cb) ->
        cb.like(root.get("createdBy"), value));
}

// Execute with pageable
Page<{Domain}> result = repository.findAll(spec, pageable);
```

### 4. searchField / searchValue Pattern (readmin standard)

When using the common `SearchRequest` with `searchField` and `searchValue`:

```java
Specification<{Domain}> spec = Specification.where(null);

if (StringUtils.hasText(request.getSearchField()) && StringUtils.hasText(request.getSearchValue())) {
    String field = request.getSearchField();
    String value = "%" + request.getSearchValue() + "%";

    switch (field) {
        case "title":
            spec = spec.and((root, query, cb) -> cb.like(root.get("title"), value));
            break;
        case "content":
            spec = spec.and((root, query, cb) -> cb.like(root.get("content"), value));
            break;
        case "createdBy":
            spec = spec.and((root, query, cb) -> cb.like(root.get("createdBy"), value));
            break;
    }
}

Page<{Domain}> result = repository.findAll(spec, pageable);
```

### 5. Usage in Controller

```java
@RestController
@RequestMapping("/api/{parentKey}/{domains}")
@RequiredArgsConstructor
public class {Domain}Controller {

    @GetMapping
    public ResponseEntity<Page<{Domain}Response>> getList(
            @ModelAttribute {Domain}SearchRequest request,
            @PageableDefault(size = 10, sort = "createdAt", direction = DESC) Pageable pageable) {

        return ResponseEntity.ok(service.getList(request, pageable));
    }
}
```

## Frontend Request Examples

```
# Keyword search
GET /api/{parentKey}/articles?keyword=notice

# Status filter
GET /api/{parentKey}/articles?status=PUBLISHED

# Combined conditions
GET /api/{parentKey}/articles?keyword=event&status=PUBLISHED&startDate=2025-01-01

# searchField/searchValue pattern
GET /api/{parentKey}/articles?searchField=title&searchValue=notice

# Pagination
GET /api/{parentKey}/articles?page=0&size=20&sort=id,desc
```

## Thymeleaf Search Form Pattern

### Admin (Bootstrap)

```html
<form th:action="@{/{parentKey}/{domains}}" method="get" class="mb-3">
    <div class="row g-2">
        <div class="col-md-3">
            <select name="status" class="form-select">
                <option value="">All statuses</option>
                <option th:each="s : ${statuses}"
                        th:value="${s}"
                        th:text="${s.description}"
                        th:selected="${param.status == s.name()}"></option>
            </select>
        </div>
        <div class="col-md-4">
            <input type="text" name="keyword" class="form-control"
                   placeholder="Search" th:value="${param.keyword}">
        </div>
        <div class="col-md-2">
            <button type="submit" class="btn btn-primary w-100">Search</button>
        </div>
    </div>
</form>
```

### Front (UX Guide)

```html
<form th:action="@{/{parentKey}/{domains}}" method="get" class="component-form">
    <div class="form-element">
        <div class="form-group">
            <label for="keyword" class="form-label">Search</label>
            <div class="component-input">
                <div class="input-field">
                    <input type="text" id="keyword" name="keyword"
                           th:value="${param.keyword}" placeholder="Enter search term">
                </div>
            </div>
        </div>
        <div class="form-group">
            <button type="submit" class="btn">
                <span class="btn-txt">Search</span>
            </button>
        </div>
    </div>
</form>
```

## Important Notes

### Required Checklist
- [ ] Add `JpaSpecificationExecutor<{Domain}>` to Repository
- [ ] Consider default values for SearchRequest
- [ ] Set pagination defaults (@PageableDefault)
- [ ] Thorough null checks (NPE prevention)

### Performance Considerations
1. **Indexes**: Review adding indexes to search target columns
2. **N+1 prevention**: Use @EntityGraph or @BatchSize
3. **Keyword search**: LIKE search has limited index utilization (consider full-text search)

### Common Mistakes
1. **Specification.where(null)**: Always start with `Specification.where(null)` for safe chaining
2. **Date range boundary**: Process endDate as less than next day 00:00:00
3. **Page numbers**: Start from 0 (convert if frontend starts from 1)
4. **String field null check**: Always check `StringUtils.hasText()` before building condition
