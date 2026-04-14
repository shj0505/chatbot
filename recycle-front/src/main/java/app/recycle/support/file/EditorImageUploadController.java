package app.recycle.support.file;

import app.recycle.core.enums.FileUploadType;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@RestController
@RequiredArgsConstructor
@Tag(name = "EditorImage", description = "에디터 이미지 업로드 API")
public class EditorImageUploadController {

    private final FileService fileService;

    @PostMapping("/api/front/editorImage/upload")
    @Operation(summary = "에디터 이미지 업로드", description = "웹 에디터에서 이미지를 업로드합니다")
    public ResponseEntity<String> upload(
            @RequestParam("editorImage") MultipartFile editorImage) throws IOException {
        UploadFile uploadFile = fileService.save(editorImage, FileUploadType.EDITOR_IMAGE);
        String inlineUrl = "/content-disposition/inline" + uploadFile.getPath() + "/" + uploadFile.getName();
        return ResponseEntity.ok(inlineUrl);
    }
}
