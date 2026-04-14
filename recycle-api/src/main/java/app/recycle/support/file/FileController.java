package app.recycle.support.file;

import app.recycle.support.file.dto.FileResponse;
import app.recycle.support.file.dto.FileUploadRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@RestController
@RequestMapping("/api/file")
@RequiredArgsConstructor
@Tag(name = "File", description = "파일 관리 API")
public class FileController {

    private final FileService fileService;

    @PostMapping("/create")
    @Operation(summary = "파일 업로드", description = "파일을 업로드합니다")
    public ResponseEntity<FileResponse> create(
            @RequestPart("reqVO") FileUploadRequest reqVO,
            @RequestPart("file") MultipartFile file) throws IOException {
        UploadFile uploadFile = fileService.save(file, reqVO.getFileUploadType());
        return ResponseEntity.ok(FileResponse.from(uploadFile));
    }

    @GetMapping("/{id}")
    @Operation(summary = "파일 정보 조회", description = "파일 ID로 메타데이터를 조회합니다")
    public ResponseEntity<FileResponse> get(@PathVariable String id) {
        return fileService.getFile(id)
                .map(file -> ResponseEntity.ok(FileResponse.from(file)))
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "파일 삭제", description = "파일을 삭제합니다")
    public ResponseEntity<Void> remove(@PathVariable String id) {
        fileService.remove(id);
        return ResponseEntity.noContent().build();
    }
}
