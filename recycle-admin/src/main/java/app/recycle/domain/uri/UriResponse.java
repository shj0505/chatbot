package app.recycle.domain.uri;

import app.recycle.core.enums.AppType;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Getter
@Builder
public class UriResponse {
    private String id;
    private String text;
    private String uri;
    private Integer orderNo;
    private String parentId;
    private Boolean showOnNavi;
    private String ogTitle;
    private String ogDesc;
    private String ogKeywords;
    private String ogImage;
    private String schemaType;
    private String schemaData;
    private AppType appType;
    private List<String> roleIds;
    private LocalDateTime createdAt;
    private String createdBy;
    private LocalDateTime updatedAt;
    private String updatedBy;

    public static UriResponse from(Uri uri) {
        List<String> roleIds = List.of();
        if (uri.getUriRoles() != null) {
            roleIds = uri.getUriRoles().stream()
                    .filter(ur -> ur.getRole() != null)
                    .map(ur -> ur.getRole().getId())
                    .collect(Collectors.toList());
        }

        return UriResponse.builder()
                .id(uri.getId())
                .text(uri.getText())
                .uri(uri.getUri())
                .orderNo(uri.getOrderNo())
                .parentId(uri.getParentId())
                .showOnNavi(uri.getShowOnNavi())
                .ogTitle(uri.getOgTitle())
                .ogDesc(uri.getOgDesc())
                .ogKeywords(uri.getOgKeywords())
                .ogImage(uri.getOgImage())
                .schemaType(uri.getSchemaType())
                .schemaData(uri.getSchemaData())
                .appType(uri.getAppType())
                .roleIds(roleIds)
                .createdAt(uri.getCreatedAt())
                .createdBy(uri.getCreatedBy())
                .updatedAt(uri.getUpdatedAt())
                .updatedBy(uri.getUpdatedBy())
                .build();
    }

    /**
     * 리스트 조회용 (roleIds 제외)
     */
    public static UriResponse simpleFrom(Uri uri) {
        return UriResponse.builder()
                .id(uri.getId())
                .text(uri.getText())
                .uri(uri.getUri())
                .orderNo(uri.getOrderNo())
                .parentId(uri.getParentId())
                .showOnNavi(uri.getShowOnNavi())
                .ogTitle(uri.getOgTitle())
                .ogDesc(uri.getOgDesc())
                .ogKeywords(uri.getOgKeywords())
                .ogImage(uri.getOgImage())
                .schemaType(uri.getSchemaType())
                .schemaData(uri.getSchemaData())
                .appType(uri.getAppType())
                .createdAt(uri.getCreatedAt())
                .createdBy(uri.getCreatedBy())
                .updatedAt(uri.getUpdatedAt())
                .updatedBy(uri.getUpdatedBy())
                .build();
    }
}
