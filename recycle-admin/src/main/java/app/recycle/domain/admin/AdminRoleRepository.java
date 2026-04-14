package app.recycle.domain.admin;

import app.recycle.domain.role.Role;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Collection;

@Repository
public interface AdminRoleRepository extends JpaRepository<AdminRole, String> {

    @Modifying
    @Query("""
            UPDATE AdminRole e
               SET e.isDeleted = true, e.deletedAt = CURRENT_TIMESTAMP, e.deletedBy = :deletedBy
             WHERE e.admin IN (:admins) AND e.role NOT IN (:excludedRoles)
            """)
    void softDeleteAllByAdmins(String deletedBy, Collection<Admin> admins, Collection<Role> excludedRoles);

    @Modifying
    @Query("""
            UPDATE AdminRole e
               SET e.isDeleted = true, e.deletedAt = CURRENT_TIMESTAMP, e.deletedBy = :deletedBy
             WHERE e.role = :role
            """)
    void softDeleteAllByRole(String deletedBy, Role role);

    @Modifying
    @Query("""
            UPDATE AdminRole e
               SET e.isDeleted = true, e.deletedAt = CURRENT_TIMESTAMP, e.deletedBy = :deletedBy
             WHERE e.id = :id
            """)
    void softDeleteById(String deletedBy, String id);
}
