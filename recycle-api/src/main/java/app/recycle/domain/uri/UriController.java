package app.recycle.domain.uri;

import app.recycle.core.enums.AppType;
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
@RequestMapping("/v1/uris")
@RequiredArgsConstructor
@Tag(name = "Uri", description = "URI/메뉴 관리 API")
public class UriController {

    private final UriService uriService;

    @PostMapping
    @Operation(summary = "URI 생성/수정", description = "URI를 생성하거나 수정합니다")
    public ResponseEntity<UriResponse> save(@Valid @RequestBody SaveUriRequest request) {
        Uri uri = new Uri(
                request.getId(),
                request.getAppType(),
                request.getParentId(),
                request.getOrderNo(),
                request.getText(),
                request.getUri(),
                request.getShowOnNavi(),
                request.getOgTitle(),
                request.getOgDesc(),
                request.getOgKeywords(),
                request.getOgImage()
        );
        Uri saved = uriService.save(uri);
        return ResponseEntity.ok(UriResponse.from(saved));
    }

    @GetMapping("/{id}")
    @Operation(summary = "URI 조회", description = "URI ID로 단건 조회합니다")
    public ResponseEntity<UriResponse> get(@PathVariable String id) {
        return uriService.getUri(id)
                .map(uri -> ResponseEntity.ok(UriResponse.from(uri)))
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping
    @Operation(summary = "URI 목록 조회", description = "URI 목록을 페이징하여 조회합니다")
    public ResponseEntity<Page<UriResponse>> list(@PageableDefault(size = 20) Pageable pageable) {
        Page<UriResponse> response = uriService.getUris(pageable)
                .map(UriResponse::from);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/roots/{appType}")
    @Operation(summary = "루트 URI 조회", description = "앱 타입별 최상위 URI 목록을 조회합니다")
    public ResponseEntity<List<UriResponse>> listRoots(@PathVariable AppType appType) {
        List<UriResponse> response = uriService.getRootUris(appType).stream()
                .map(UriResponse::from)
                .collect(Collectors.toList());
        return ResponseEntity.ok(response);
    }

    @GetMapping("/children/{parentId}")
    @Operation(summary = "하위 URI 조회", description = "특정 부모의 하위 URI 목록을 조회합니다")
    public ResponseEntity<List<UriResponse>> listChildren(@PathVariable String parentId) {
        List<UriResponse> response = uriService.getChildUris(parentId).stream()
                .map(UriResponse::from)
                .collect(Collectors.toList());
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "URI 삭제", description = "URI를 삭제합니다")
    public ResponseEntity<Void> remove(@PathVariable String id) {
        uriService.remove(id);
        return ResponseEntity.noContent().build();
    }

    @Getter
    @Builder
    public static class UriResponse {
        private String id;
        private AppType appType;
        private String parentId;
        private Integer orderNo;
        private String text;
        private String uri;
        private Boolean showOnNavi;
        private String ogTitle;
        private String ogDesc;
        private String ogKeywords;
        private String ogImage;

        public static UriResponse from(Uri u) {
            return UriResponse.builder()
                    .id(u.getId())
                    .appType(u.getAppType())
                    .parentId(u.getParentId())
                    .orderNo(u.getOrderNo())
                    .text(u.getText())
                    .uri(u.getUri())
                    .showOnNavi(u.getShowOnNavi())
                    .ogTitle(u.getOgTitle())
                    .ogDesc(u.getOgDesc())
                    .ogKeywords(u.getOgKeywords())
                    .ogImage(u.getOgImage())
                    .build();
        }
    }

    @Getter
    @Setter
    @NoArgsConstructor
    public static class SaveUriRequest {
        @NotBlank(message = "URI ID는 필수입니다")
        private String id;
        private AppType appType;
        private String parentId;
        private Integer orderNo;
        private String text;
        private String uri;
        private Boolean showOnNavi = true;
        private String ogTitle;
        private String ogDesc;
        private String ogKeywords;
        private String ogImage;
    }
}
