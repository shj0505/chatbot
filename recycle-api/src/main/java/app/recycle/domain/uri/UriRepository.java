package app.recycle.domain.uri;

import app.recycle.core.enums.AppType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface UriRepository extends JpaRepository<Uri, String>, JpaSpecificationExecutor<Uri> {

    List<Uri> findByAppTypeAndParentIdIsNullOrderByOrderNoAsc(AppType appType);

    List<Uri> findByParentIdOrderByOrderNoAsc(String parentId);

    @Modifying
    @Query("UPDATE Uri e SET e.isDeleted = true, e.deletedAt = CURRENT_TIMESTAMP, e.deletedBy = :deletedBy WHERE e.id = :id")
    void softDeleteById(String deletedBy, String id);
}
