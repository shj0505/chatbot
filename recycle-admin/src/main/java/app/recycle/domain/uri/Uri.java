package app.recycle.domain.uri;

import app.recycle.core.entity.AuditEntity;
import app.recycle.core.enums.AppType;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.BatchSize;
import org.hibernate.annotations.Comment;
import org.hibernate.annotations.SQLRestriction;

import java.util.Set;

@Entity
@Table(name = "uri")
@Getter
@Setter
@NoArgsConstructor
@Comment("URI 테이블")
@SQLRestriction(value = "is_deleted = false")
public class Uri extends AuditEntity {

    public Uri(String id) {
        this.id = id;
    }

    public Uri(String id, AppType appType, String parentId, Integer orderNo, String text,
               String uri, Boolean showOnNavi, String ogTitle, String ogDesc,
               String ogKeywords, String ogImage, String schemaType, String schemaData) {
        this.id = id;
        this.appType = appType;
        this.parentId = parentId;
        this.orderNo = orderNo;
        this.text = text;
        this.uri = uri;
        this.showOnNavi = showOnNavi;
        this.ogTitle = ogTitle;
        this.ogDesc = ogDesc;
        this.ogKeywords = ogKeywords;
        this.ogImage = ogImage;
        this.schemaType = schemaType;
        this.schemaData = schemaData;
    }

    @Id
    @Comment("URI 아이디")
    private String id;

    @Column
    @Enumerated(EnumType.STRING)
    @Comment("앱 타입")
    private AppType appType;

    @Column
    @Comment("부모 아이디")
    private String parentId;

    @Column
    @Comment("정렬순서")
    private Integer orderNo;

    @Column
    @Comment("메뉴명")
    private String text;

    @Column
    @Comment("URI 경로")
    private String uri;

    @Column
    @Comment("노출여부")
    private Boolean showOnNavi;

    @Column
    @Comment("og 제목")
    private String ogTitle;

    @Column
    @Comment("og 설명")
    private String ogDesc;

    @Column
    @Comment("og 키워드")
    private String ogKeywords;

    @Column
    @Comment("og 이미지 URL")
    private String ogImage;

    @Column
    @Comment("Schema.org 타입")
    private String schemaType;

    @Column(columnDefinition = "TEXT")
    @Comment("Schema.org JSON-LD 데이터")
    private String schemaData;

    @OneToMany(fetch = FetchType.LAZY, cascade = CascadeType.REMOVE)
    @BatchSize(size = 100)
    @JoinColumn(name = "parentId", referencedColumnName = "id", insertable = false, updatable = false)
    @OrderBy("orderNo ASC")
    private Set<Uri> children;

    @OneToMany(mappedBy = "uri")
    @BatchSize(size = 100)
    private Set<UriRole> uriRoles;
}
