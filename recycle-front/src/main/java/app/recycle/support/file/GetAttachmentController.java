package app.recycle.support.file;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.nio.file.Paths;

@RestController
@RequiredArgsConstructor
@Tag(name = "Attachment", description = "파일 다운로드 API")
public class GetAttachmentController {

    private final FileService fileService;

    @Value("${path.upload.public:${user.home}/upload/public}")
    private String publicUploadPath;

    @GetMapping("/content-disposition/attachment/{fileId}")
    @Operation(summary = "파일 다운로드", description = "파일을 다운로드합니다")
    public ResponseEntity<Resource> download(@PathVariable String fileId) throws Exception {
        UploadFile uploadFile = fileService.getFile(fileId)
                .orElseThrow(() -> new IllegalArgumentException("파일을 찾을 수 없습니다: " + fileId));

        Path filePath = Paths.get(publicUploadPath, uploadFile.getPath(), uploadFile.getName());
        Resource resource = new UrlResource(filePath.toUri());

        if (!resource.exists()) {
            return ResponseEntity.notFound().build();
        }

        String encodedFilename = URLEncoder.encode(uploadFile.getOriginName(), StandardCharsets.UTF_8)
                .replace("+", "%20");

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename*=UTF-8''" + encodedFilename)
                .body(resource);
    }
}
