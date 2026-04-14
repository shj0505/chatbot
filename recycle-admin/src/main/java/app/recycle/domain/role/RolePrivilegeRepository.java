package app.recycle.domain.role;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface RolePrivilegeRepository extends JpaRepository<RolePrivilege, String> {

    @Modifying
    @Query("UPDATE RolePrivilege e SET e.isDeleted = true, e.deletedAt = CURRENT_TIMESTAMP, e.deletedBy = :deletedBy WHERE e.role.id = :roleId")
    void softDeleteByRoleId(String deletedBy, String roleId);

    @Modifying
    @Query("UPDATE RolePrivilege e SET e.isDeleted = true, e.deletedAt = CURRENT_TIMESTAMP, e.deletedBy = :deletedBy WHERE e.id = :id")
    void softDeleteById(String deletedBy, String id);
}
