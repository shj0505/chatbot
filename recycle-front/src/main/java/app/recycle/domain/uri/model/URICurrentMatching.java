package app.recycle.domain.uri.model;

import app.recycle.core.enums.AppType;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.util.Set;

@Getter
@Setter
@AllArgsConstructor
public class URICurrentMatching {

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
    private Set<String> roles;
}
