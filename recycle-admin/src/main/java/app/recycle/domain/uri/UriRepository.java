package app.recycle.domain.uri;

import app.recycle.core.enums.AppType;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UriRepository extends JpaRepository<Uri, String>, JpaSpecificationExecutor<Uri> {

    List<Uri> findByAppTypeAndParentIdIsNullOrderByOrderNoAsc(AppType appType);

    List<Uri> findByParentIdOrderByOrderNoAsc(String parentId);

    @EntityGraph(attributePaths = {"uriRoles", "uriRoles.role"})
    Optional<Uri> findWithRolesById(String id);

    @Query("SELECT DISTINCT u.parentId FROM Uri u WHERE u.appType = :appType AND u.parentId IS NOT NULL AND u.isDeleted = false")
    List<String> findDistinctParentIdsByAppType(@Param("appType") AppType appType);

    @Query("SELECT COALESCE(MAX(u.orderNo), 0) FROM Uri u WHERE u.parentId = :parentId AND u.isDeleted = false")
    Integer findMaxOrderNoByParentId(@Param("parentId") String parentId);

    @Query("SELECT COALESCE(MAX(u.orderNo), 0) FROM Uri u WHERE u.parentId IS NULL AND u.appType = :appType AND u.isDeleted = false")
    Integer findMaxOrderNoByAppTypeAndParentIdIsNull(@Param("appType") AppType appType);

    @Modifying
    @Query("UPDATE Uri e SET e.isDeleted = true, e.deletedAt = CURRENT_TIMESTAMP, e.deletedBy = :deletedBy WHERE e.id = :id")
    void softDeleteById(String deletedBy, String id);

    @Modifying
    @Query("DELETE FROM Uri e WHERE e.appType = :appType")
    void deleteAllByAppType(AppType appType);
}
