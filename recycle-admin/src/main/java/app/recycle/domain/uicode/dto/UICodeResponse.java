package app.recycle.domain.uicode.dto;

import app.recycle.domain.uicode.UICode;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Getter
@Builder
public class UICodeResponse {
    private String id;
    private String parentId;
    private Integer orderNo;
    private String codeText;
    private String codeValue;
    private String msgCode;
    private Boolean inUse;
    private List<UICodeResponse> children;
    private LocalDateTime createdAt;
    private String createdBy;
    private LocalDateTime updatedAt;
    private String updatedBy;

    public static UICodeResponse from(UICode uiCode) {
        return from(uiCode, false);
    }

    public static UICodeResponse from(UICode uiCode, boolean includeChildren) {
        List<UICodeResponse> children = null;
        if (includeChildren && uiCode.getChildren() != null && !uiCode.getChildren().isEmpty()) {
            children = uiCode.getChildren().stream()
                    .map(child -> UICodeResponse.from(child, true))
                    .collect(Collectors.toList());
        }

        return UICodeResponse.builder()
                .id(uiCode.getId())
                .parentId(uiCode.getParentId())
                .orderNo(uiCode.getOrderNo())
                .codeText(uiCode.getCodeText())
                .codeValue(uiCode.getCodeValue())
                .msgCode(uiCode.getMsgCode())
                .inUse(uiCode.getInUse())
                .children(children)
                .createdAt(uiCode.getCreatedAt())
                .createdBy(uiCode.getCreatedBy())
                .updatedAt(uiCode.getUpdatedAt())
                .updatedBy(uiCode.getUpdatedBy())
                .build();
    }
}
