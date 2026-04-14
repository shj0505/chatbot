package app.recycle.support.file;

import app.recycle.core.entity.AuditEntity;
import app.recycle.core.enums.FileUploadType;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.Comment;
import org.hibernate.annotations.SQLRestriction;

@Entity
@Comment("공용 첨부파일 테이블")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@SQLRestriction(value = "is_deleted = false")
public class UploadFile extends AuditEntity {

    @Id
    @Column(nullable = false, length = 36)
    @Comment("첨부 파일 아이디")
    private String id;

    @Enumerated(EnumType.STRING)
    @Comment("파일타입")
    private FileUploadType type;

    @Comment("파일경로")
    private String path;

    @Comment("파일명")
    private String name;

    @Comment("원본파일명")
    private String originName;

    @Comment("파일크기")
    private Long fileLength;

    @Column(length = 50)
    @Comment("소유자 타입")
    private String ownerType;

    @Column(length = 36)
    @Comment("소유자 ID")
    private String ownerId;

    public UploadFile(String id) {
        this.id = id;
    }
}
