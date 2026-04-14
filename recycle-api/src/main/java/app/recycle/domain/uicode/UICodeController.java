package app.recycle.domain.uicode;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/v1/uicodes")
@RequiredArgsConstructor
@Tag(name = "UICode", description = "UI 코드 관리 API")
public class UICodeController {

    private final UICodeService uiCodeService;

    @PostMapping
    @Operation(summary = "UI 코드 생성/수정", description = "UI 코드를 생성하거나 수정합니다")
    public ResponseEntity<UICodeResponse> save(@Valid @RequestBody SaveUICodeRequest request) {
        UICode uiCode = new UICode(
                request.getId(),
                request.getParentId(),
                request.getOrderNo(),
                request.getCodeText(),
                request.getCodeValue(),
                request.getMsgCode(),
                request.getInUse(),
                null
        );
        UICode saved = uiCodeService.save(uiCode);
        return ResponseEntity.ok(UICodeResponse.from(saved));
    }

    @GetMapping("/{id}")
    @Operation(summary = "UI 코드 조회", description = "UI 코드 ID로 단건 조회합니다")
    public ResponseEntity<UICodeResponse> get(@PathVariable String id) {
        return uiCodeService.getUICode(id)
                .map(code -> ResponseEntity.ok(UICodeResponse.from(code)))
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping
    @Operation(summary = "UI 코드 목록 조회", description = "UI 코드 목록을 페이징하여 조회합니다")
    public ResponseEntity<Page<UICodeResponse>> list(@PageableDefault(size = 20) Pageable pageable) {
        Page<UICodeResponse> response = uiCodeService.getUICodes(pageable)
                .map(UICodeResponse::from);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/roots")
    @Operation(summary = "루트 UI 코드 조회", description = "최상위 UI 코드 목록을 조회합니다")
    public ResponseEntity<List<UICodeResponse>> listRoots() {
        List<UICodeResponse> response = uiCodeService.getRootCodes().stream()
                .map(UICodeResponse::from)
                .collect(Collectors.toList());
        return ResponseEntity.ok(response);
    }

    @GetMapping("/children/{parentId}")
    @Operation(summary = "하위 UI 코드 조회", description = "특정 부모의 하위 UI 코드 목록을 조회합니다")
    public ResponseEntity<List<UICodeResponse>> listChildren(@PathVariable String parentId) {
        List<UICodeResponse> response = uiCodeService.getChildCodes(parentId).stream()
                .map(UICodeResponse::from)
                .collect(Collectors.toList());
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "UI 코드 삭제", description = "UI 코드를 삭제합니다")
    public ResponseEntity<Void> remove(@PathVariable String id) {
        uiCodeService.remove(id);
        return ResponseEntity.noContent().build();
    }

    @Getter
    @Builder
    public static class UICodeResponse {
        private String id;
        private String parentId;
        private Integer orderNo;
        private String codeText;
        private String codeValue;
        private String msgCode;
        private Boolean inUse;

        public static UICodeResponse from(UICode code) {
            return UICodeResponse.builder()
                    .id(code.getId())
                    .parentId(code.getParentId())
                    .orderNo(code.getOrderNo())
                    .codeText(code.getCodeText())
                    .codeValue(code.getCodeValue())
                    .msgCode(code.getMsgCode())
                    .inUse(code.getInUse())
                    .build();
        }
    }

    @Getter
    @Setter
    @NoArgsConstructor
    public static class SaveUICodeRequest {
        @NotBlank(message = "코드 ID는 필수입니다")
        private String id;
        private String parentId;
        private Integer orderNo;
        private String codeText;
        private String codeValue;
        private String msgCode;
        private Boolean inUse = true;
    }
}
