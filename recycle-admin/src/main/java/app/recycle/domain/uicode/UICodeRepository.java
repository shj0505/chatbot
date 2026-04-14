package app.recycle.domain.uicode;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface UICodeRepository extends JpaRepository<UICode, String>, JpaSpecificationExecutor<UICode> {

    List<UICode> findByParentIdIsNullOrderByOrderNoAsc();

    List<UICode> findByParentIdOrderByOrderNoAsc(String parentId);

    @Query("SELECT DISTINCT u.parentId FROM UICode u WHERE u.parentId IS NOT NULL AND u.isDeleted = false")
    List<String> findDistinctParentIds();

    @Query("SELECT COALESCE(MAX(u.orderNo), 0) FROM UICode u WHERE u.parentId = :parentId AND u.isDeleted = false")
    Integer findMaxOrderNoByParentId(String parentId);

    @Query("SELECT COALESCE(MAX(u.orderNo), 0) FROM UICode u WHERE u.parentId IS NULL AND u.isDeleted = false")
    Integer findMaxOrderNoByParentIdIsNull();

    @Modifying
    @Query("UPDATE UICode e SET e.isDeleted = true, e.deletedAt = CURRENT_TIMESTAMP, e.deletedBy = :deletedBy WHERE e.id = :id")
    void softDeleteById(String deletedBy, String id);
}
