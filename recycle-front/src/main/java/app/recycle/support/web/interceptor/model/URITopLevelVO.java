package app.recycle.support.web.interceptor.model;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@AllArgsConstructor
public class URITopLevelVO {

    private String id;
    private String text;
    private String uri;
    private Boolean showOnNavi;
    private List<URITopLevelVO> children;
}
