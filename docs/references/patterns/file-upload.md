# File Upload Pattern

## Overview

Pattern applied when adding file attachment functionality to a domain.
**Uses existing FileController + FileService**; does not create a new upload controller.
**No intermediate tables are created.** The `ownerType`/`ownerId` fields in the UploadFile table link to domains.

## Applicable To

- Boards requiring image attachments
- Features requiring document attachments
- Multiple file uploads

## Core Structure

```
UploadFile (single shared table)
- id (UUID, PK)
- type             <- FileUploadType Enum
- path             <- Relative storage path (/notice/202602)
- name             <- Stored filename (uuid.ext)
- originName       <- Original filename
- fileLength       <- File size
- ownerType        <- "NOTICE", "ARTICLE", etc. (string)
- ownerId          <- Domain Entity's ID

Note: Do not add @OneToMany relationship to domain Entity.
Note: Query files via FileService.getFilesByOwner(ownerType, ownerId).
```

## Implementation Flow

```
1. File upload (shared FileController)
   POST /api/file/create
   - multipart: reqVO(FileUploadType), file
   -> Creates UploadFile (ownerType/ownerId is null)
   -> Returns UUID

2. Pass fileMappingId as comma-separated string when saving domain
   POST /api/{parentKey}/{domain}/create
   Request: { title, content, fileMappingId: "uuid1,uuid2" }

3. Controller calls fileService.syncFiles() after save
   -> New files: set ownerType/ownerId
   -> Removed files: soft delete
```

## Files to Add/Modify

```
Files that need modification when adding file attachment to a domain:

support/file/
└── FileUploadType.java          # Add new type (1 location)

domain/{domain}/
├── {Domain}Controller.java      # OWNER_TYPE constant + syncFiles call (modify)
├── dto/
│   ├── {Domain}SaveCommand.java # Add fileMappingId field (modify)
│   └── {Domain}Response.java    # Add uploadFiles field (modify)
└── (Domain Entity needs no modification)

templates/{domain}/
├── {domain}.html                # Add file upload UI (modify)
└── {domain}s.html               # Show list thumbnail (if needed)
```

## Implementation Steps

### 1. Add New Type to FileUploadType Enum

```java
// support/file/FileUploadType.java
public enum FileUploadType {
    // Existing types...

    // Newly added
    {DOMAIN}_FILE(
        FileStorageType.LOCAL,
        "/{domain}",
        Set.of(AcceptableFileType.IMAGE, AcceptableFileType.EXCEL,
               AcceptableFileType.PPT, AcceptableFileType.HWP,
               AcceptableFileType.WORD, AcceptableFileType.CSV,
               AcceptableFileType.TXT, AcceptableFileType.PDF,
               AcceptableFileType.ZIP));
}
```

### 2. Add OWNER_TYPE Constant and FileService Integration to Controller

```java
@RestController
@RequiredArgsConstructor
public class {Domain}Controller {

    private final {Domain}Service service;
    private final FileService fileService;

    private static final String OWNER_TYPE = "{DOMAIN}";

    // Create
    @PostMapping("/api/{parentKey}/{domain}/create")
    public ResponseEntity<?> create(@Valid {Domain}Request reqVO, BindingResult bindingResult) {
        // ... validation omitted
        {Domain} entity = service.save(reqVO.toCommand());
        fileService.syncFiles(OWNER_TYPE, entity.getId(), reqVO.getFileMappingId());
        return ResponseEntity.ok(entity);
    }

    // Update
    @PutMapping("/api/{parentKey}/{domain}/update")
    public ResponseEntity<?> update(@Valid {Domain}Request reqVO, BindingResult bindingResult) {
        // ... validation omitted
        {Domain} entity = service.save(reqVO.toCommand());
        fileService.syncFiles(OWNER_TYPE, entity.getId(), reqVO.getFileMappingId());
        return ResponseEntity.ok(entity);
    }

    // Detail query (includes files)
    @GetMapping("/api/{parentKey}/{domain}/{id}")
    public ResponseEntity<?> get(@PathVariable String id) {
        return service.get(id)
            .map(entity -> {
                List<FileResponse> files = fileService.getFileResponsesByOwner(OWNER_TYPE, entity.getId());
                return ResponseEntity.ok({Domain}Response.from(entity, files));
            })
            .orElse(ResponseEntity.notFound().build());
    }

    // List query (includes thumbnails)
    @GetMapping("/api/{parentKey}/{domain}")
    public ResponseEntity<?> list(Pageable pageable) {
        Page<{Domain}> page = service.getList(pageable);

        List<String> ids = page.getContent().stream().map({Domain}::getId).toList();
        Map<String, String> thumbnails = fileService.getThumbnailUrls(OWNER_TYPE, ids);

        Page<Map<String, Object>> response = page.map(entity -> {
            Map<String, Object> map = new LinkedHashMap<>();
            // ... basic fields
            map.put("thumbnailUrl", thumbnails.get(entity.getId()));
            return map;
        });
        return ResponseEntity.ok(response);
    }

    // Delete
    @DeleteMapping("/api/{parentKey}/{domain}/remove")
    public ResponseEntity<Void> remove(@RequestParam("selectIds") Set<String> selectIds) {
        service.remove(selectIds);
        selectIds.forEach(id -> fileService.removeFilesByOwner(OWNER_TYPE, id));
        return ResponseEntity.noContent().build();
    }

    // Request DTO (Controller inner class)
    @Getter @Setter @NoArgsConstructor
    public static class {Domain}Request {
        private String id;
        @NotBlank(message = "제목은 필수입니다")
        private String title;
        private String content;
        private String fileMappingId;  // Comma-separated file UUID list

        public {Domain}SaveCommand toCommand() {
            return {Domain}SaveCommand.builder()
                .id(id).title(title).content(content)
                .fileMappingId(fileMappingId)
                .build();
        }
    }
}
```

### 3. Add fileMappingId Field to SaveCommand

```java
@Getter @Builder @NoArgsConstructor @AllArgsConstructor
public class {Domain}SaveCommand {
    private String id;
    private String title;
    private String content;
    private String fileMappingId;  // Added
}
```

### 4. Include File Info in Response DTO

```java
@Getter @Builder
public class {Domain}Response {
    private String id;
    private String title;
    private String content;
    private List<FileResponse> uploadFiles;  // Added
    // ... other fields

    public static {Domain}Response from({Domain} entity, List<FileResponse> uploadFiles) {
        return {Domain}Response.builder()
            .id(entity.getId())
            .title(entity.getTitle())
            .content(entity.getContent())
            .uploadFiles(uploadFiles)
            // ... other fields
            .build();
    }
}
```

**Reference: FileResponse structure (shared, no modification needed)**
```java
@Getter @Builder
public class FileResponse {
    private String id;
    private FileUploadType type;
    private String path;
    private String name;
    private String originName;
    private Long fileLength;
    private String referURL;       // For inline display: /content-disposition/inline{path}/{name}
    private String attachmentURL;  // For download: /content-disposition/attachment/{id}
}
```

---

## File Display (Admin / Front)

### 2 URL Usage Rules

| URL | Content-Disposition | Purpose |
|-----|-------------------|---------|
| `referURL` | `inline` | Display image directly in browser |
| `attachmentURL` | `attachment` | File download (save dialog) |

### Admin Template

**Create/Edit form - File upload UI:**
```html
<!-- File upload area -->
<div class="mb-3 mt-4">
  <label class="form-label d-block">첨부 파일</label>
  <div class="input-group flex-wrap w-50">
    <input class="form-control mb-2" type="file" name="publicFile"
           onchange="uiUtil.uploadFile('{DOMAIN}_FILE', this);">
    <div class="invalid-feedback fw-bold">에러 메세지</div>
  </div>
</div>
```

> ⚠️ `uiUtil.addFileInput()` / `formControl.addFileInput()` 함수는 존재하지 않음.
> HTML에 `<input type="file">` 직접 배치 + `onchange`에서 `uiUtil.uploadFile()` 호출.

**JS - Display existing files on detail view:**
```javascript
// Iterate over uploadFiles from API response
if (res.uploadFiles && res.uploadFiles.length > 0) {
    res.uploadFiles.forEach((uploadFile) => {
        const input = $('input[name=publicFile]')[0];
        const inputGroup = $(input).parent('.input-group');
        inputGroup.append(`<input type="hidden" name="fileMappingId" value="${uploadFile.id}"/>`);
        uiUtil.showFileInfo(input, uploadFile, false);
    });
}
```

**uiUtil.showFileInfo behavior:**
- `showImg=true` -> Image preview via `referURL` + file info + delete button
- `showImg=false` -> File info (download link) + delete button (no image)

**List - Thumbnail display:**
```javascript
// Display thumbnail image when rendering list (only image files are auto-filtered)
ct.thumbnailUrl
  ? `<img src="${ct.thumbnailUrl}" style="width: 25px;" class="img-thumbnail"/>`
  : ''
```

### Front Template

**Detail page - File display (branching by FileUploadType):**
```javascript
res.uploadFiles.forEach(function(uploadFile) {
    switch (uploadFile.type.name) {
        case '{DOMAIN}_REP':       // Representative image
            uiUtil.showFrontFileInfo(input, uploadFile, true);   // Show image
            break;
        case '{DOMAIN}_PUBLIC':    // General attachment
            uiUtil.showFrontFileInfo(input, uploadFile, false);  // Download link
            break;
    }
});
```

**Simple download link only (for notices, etc.):**
```javascript
$(response.uploadFiles).each((idx, file) => {
    uploadFilesDiv.append(`
        <div class="d-flex align-items-center mb-1">
            <a href="${file.attachmentURL}" class="me-2">${file.originName}</a>
            <span class="text-muted">(${Math.ceil(file.fileLength / 1024)}KB)</span>
        </div>
    `);
});
```

### Image vs File Branching Summary

| Scenario | Branching Criteria | Image Display |
|----------|-------------------|---------------|
| Admin create/edit | Input's `accept="image/*"` attribute | Preview if accept is image |
| Admin list | File extension (jpg/png/gif/webp/svg) | 25px thumbnail |
| Front detail | `FileUploadType.name` (REP/PUBLIC) | Image if REP type |
| Front simple display | No distinction | Download link only |

### When FileUploadType Separation Is Needed

Register 2 types when representative image and general attachments need separate display:

```java
{DOMAIN}_REP(FileStorageType.LOCAL, "/{domain}",
    Set.of(AcceptableFileType.IMAGE)),                    // Representative image only

{DOMAIN}_PUBLIC(FileStorageType.LOCAL, "/{domain}",
    Set.of(AcceptableFileType.IMAGE, AcceptableFileType.EXCEL, ...))  // All files
```

Use a single type when separation is unnecessary:

```java
{DOMAIN}_FILE(FileStorageType.LOCAL, "/{domain}",
    Set.of(AcceptableFileType.IMAGE, AcceptableFileType.EXCEL, ...))  // All files
```

---

## Important Notes

### Required Checklist
- [ ] Add new type to FileUploadType
- [ ] Declare `OWNER_TYPE` constant in Controller
- [ ] Call `fileService.syncFiles()` in Controller (create/update)
- [ ] Call `fileService.getFileResponsesByOwner()` in Controller (detail query)
- [ ] Call `fileService.removeFilesByOwner()` in Controller (delete)
- [ ] Add `fileMappingId` field to Request DTO
- [ ] Add `List<FileResponse> uploadFiles` field to Response DTO
- [ ] Add file upload UI + `uiUtil.uploadFile()` integration to template

### Common Mistakes
1. **Creating new FileController**: Must use existing shared FileController
2. **Creating intermediate table**: Not needed. Use ownerType/ownerId pattern
3. **Adding file relationship to domain Entity**: Not needed. Query via FileService
4. **Missing file type registration**: Forgetting to add to FileUploadType Enum
5. **Missing syncFiles call**: Must call on create/update to link files
6. **Missing file cleanup on delete**: Forgetting removeFilesByOwner call
