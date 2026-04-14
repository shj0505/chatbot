# Board CRUD Pattern

## Overview

Standard CRUD pattern applied to board-type features (FAQ, Q&A, Notice, Event, etc.).

## Applicable To

- FAQ, Q&A, Notice, Event boards
- News, Resource library, Gallery
- All features with list/detail/create/edit structure

## File Structure

```
domain/{domain}/
├── {Domain}.java              # Entity
├── {Domain}Repository.java    # JPA Repository
├── {Domain}Service.java       # Business logic
├── {Domain}Controller.java    # REST API
├── {Domain}WebController.java # Thymeleaf controller (Admin)
└── dto/
    ├── Create{Domain}Request.java   # Create request
    ├── Update{Domain}Request.java   # Update request
    ├── {Domain}Response.java        # Response
    └── {Domain}SearchRequest.java   # Search criteria

templates/{domain}/
├── list.html                  # List page
├── detail.html                # Detail page
└── form.html                  # Create/Edit form
```

## Entity Pattern

```java
@Entity
@Table(name = "{table_name}")
@SQLDelete(sql = "UPDATE {table_name} SET is_deleted = true WHERE id = ?")
@SQLRestriction("is_deleted = false")
public class {Domain} extends AuditEntity {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 200)
    private String title;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String content;

    @Column(nullable = false)
    @ColumnDefault("0")
    private Integer viewCount = 0;

    // Factory method (static factory)
    public static {Domain} create(String title, String content) {
        {Domain} entity = new {Domain}();
        entity.title = title;
        entity.content = content;
        return entity;
    }

    // Update method
    public void update(String title, String content) {
        this.title = title;
        this.content = content;
    }

    // Increment view count
    public void increaseViewCount() {
        this.viewCount++;
    }
}
```

## Service Pattern

```java
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class {Domain}Service {

    private final {Domain}Repository repository;

    // List query (paginated)
    public Page<{Domain}Response> getList({Domain}SearchRequest request, Pageable pageable) {
        return repository.search(request, pageable)
                .map({Domain}Response::from);
    }

    // Single query
    public {Domain}Response getById(Long id) {
        {Domain} entity = findById(id);
        entity.increaseViewCount();
        return {Domain}Response.from(entity);
    }

    // Create
    @Transactional
    public {Domain}Response create(Create{Domain}Request request) {
        {Domain} entity = {Domain}.create(
            request.getTitle(),
            request.getContent()
        );
        repository.save(entity);
        return {Domain}Response.from(entity);
    }

    // Update
    @Transactional
    public {Domain}Response update(Long id, Update{Domain}Request request) {
        {Domain} entity = findById(id);
        entity.update(request.getTitle(), request.getContent());
        return {Domain}Response.from(entity);
    }

    // Delete (Soft Delete)
    @Transactional
    public void delete(Long id) {
        {Domain} entity = findById(id);
        repository.delete(entity);
    }

    private {Domain} findById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.{DOMAIN}_NOT_FOUND));
    }
}
```

## Controller Pattern

```java
@RestController
@RequestMapping("/api/{parentKey}/{domains}")  // {parentKey} determined by menu location
@RequiredArgsConstructor
public class {Domain}Controller {

    private final {Domain}Service service;

    @GetMapping
    public ResponseEntity<Page<{Domain}Response>> getList(
            {Domain}SearchRequest request,
            @PageableDefault(size = 10, sort = "id", direction = DESC) Pageable pageable) {
        return ResponseEntity.ok(service.getList(request, pageable));
    }

    @GetMapping("/{id}")
    public ResponseEntity<{Domain}Response> getById(@PathVariable Long id) {
        return ResponseEntity.ok(service.getById(id));
    }

    @PostMapping("/create")
    public ResponseEntity<{Domain}Response> create(
            @Valid @RequestBody Create{Domain}Request request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(service.create(request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<{Domain}Response> update(
            @PathVariable Long id,
            @Valid @RequestBody Update{Domain}Request request) {
        return ResponseEntity.ok(service.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
```

## Important Notes

### Required Checklist
- [ ] AuditEntity inheritance (createdAt, updatedAt, createdBy, updatedBy)
- [ ] Soft Delete applied (@SQLDelete, @SQLRestriction)
- [ ] Add NOT_FOUND to ErrorCode Enum
- [ ] Add Uri/UriRole data to DataInitializer
- [ ] Update messages/uri.properties
- [ ] Update messages/operation.properties

### Common Mistakes
1. **Missing view count increment**: Must call increaseViewCount() in getById
2. **Missing transaction**: @Transactional required on update/delete methods
3. **Pageable defaults**: size=10, sort=id DESC is typical
