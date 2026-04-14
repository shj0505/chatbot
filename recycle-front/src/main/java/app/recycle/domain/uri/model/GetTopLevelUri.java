package app.recycle.domain.uri.model;

import app.recycle.core.enums.AppType;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@AllArgsConstructor
public class GetTopLevelUri {

    private String id;
    private AppType appType;
    private String text;
    private String uri;
    private Boolean showOnNavi;
    private Integer orderNo;
    private List<GetTopLevelUri> children;
}
