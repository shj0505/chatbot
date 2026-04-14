package app.recycle.domain.uri;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
public class GetUriAncestry {
    private String id;
    private String parentId;
    private String uri;
    private String text;
}
