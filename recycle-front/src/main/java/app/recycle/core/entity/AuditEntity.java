package app.recycle.core.entity;

import jakarta.persistence.Column;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.MappedSuperclass;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.Comment;
import org.springframework.data.annotation.CreatedBy;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedBy;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

@EntityListeners(AuditingEntityListener.class)
@MappedSuperclass
@Getter
@Setter
public class AuditEntity {

    @CreatedDate
    @Column(updatable = false)
    @Comment(value = "생성일")
    private LocalDateTime createdAt;

    @CreatedBy
    @Column(updatable = false)
    @Comment(value = "생성자 아이디")
    private String createdBy = "SYSTEM";

    @LastModifiedDate
    @Comment(value = "수정일")
    private LocalDateTime updatedAt;

    @LastModifiedBy
    @Comment(value = "수정자 아이디")
    private String updatedBy;

    @Column(name = "deleted_at")
    @Comment(value = "삭제일시")
    private LocalDateTime deletedAt;

    @Column(name = "deleted_by")
    @Comment(value = "삭제자 아이디")
    protected String deletedBy;

    @Column(name = "is_deleted")
    @Comment(value = "삭제 여부")
    private Boolean isDeleted = false;
}
