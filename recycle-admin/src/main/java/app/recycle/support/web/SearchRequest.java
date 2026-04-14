package app.recycle.support.web;

import lombok.Getter;
import lombok.Setter;
import org.thymeleaf.util.StringUtils;

@Getter
@Setter
public class SearchRequest {
    private Integer page;
    private String sort;
    private Integer size;
    private String searchField;
    private String searchValue;
    private String searchOpen;

    // users, admins 검색
    private String searchRole;

    // operationLog 검색
    private String searchAppType;
    private String searchOperationType;

    public Integer getPage() {
        return page != null ? page : 0;
    }

    public String getSort() {
        return StringUtils.isEmpty(sort) ? "createdAt,DESC" : sort;
    }

    public Integer getSize() {
        return size != null ? size : 10;
    }

    // pageSize alias for size (template compatibility)
    public void setPageSize(Integer pageSize) {
        this.size = pageSize;
    }

    public Integer getPageSize() {
        return getSize();
    }
}
