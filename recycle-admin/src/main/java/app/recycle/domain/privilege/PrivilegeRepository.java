package app.recycle.domain.privilege;

import app.recycle.core.enums.AppType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PrivilegeRepository extends JpaRepository<Privilege, String> {

    List<Privilege> findByAppTypeOrderByOrderNoAsc(AppType appType);

    @Query("SELECT COALESCE(MAX(p.orderNo), 0) FROM Privilege p WHERE p.appType = :appType")
    Integer findMaxOrderNoByAppType(@Param("appType") AppType appType);

    @Modifying
    @Query("UPDATE Privilege p SET p.isDeleted = true, p.deletedAt = CURRENT_TIMESTAMP, p.deletedBy = :deletedBy WHERE p.id = :id")
    void softDeleteById(@Param("id") String id, @Param("deletedBy") String deletedBy);
}
