package app.recycle.domain.role;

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
public interface RoleRepository extends JpaRepository<Role, String>, JpaSpecificationExecutor<Role> {

    List<Role> findByAppTypeOrderByOrderNoAsc(AppType appType);

    @EntityGraph(attributePaths = {"rolePrivileges", "rolePrivileges.privilege"})
    Optional<Role> findWithPrivilegesById(String id);

    @EntityGraph(attributePaths = {"rolePrivileges", "rolePrivileges.privilege"})
    List<Role> findWithPrivilegesByAppTypeOrderByOrderNoAsc(AppType appType);

    @Query("SELECT COALESCE(MAX(r.orderNo), 0) FROM Role r WHERE r.appType = :appType AND r.isDeleted = false")
    Integer findMaxOrderNoByAppType(@Param("appType") AppType appType);

    @Modifying
    @Query("UPDATE Role e SET e.isDeleted = true, e.deletedAt = CURRENT_TIMESTAMP, e.deletedBy = :deletedBy WHERE e.id = :id")
    void softDeleteById(String deletedBy, String id);
}
