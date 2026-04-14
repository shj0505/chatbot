package app.recycle.domain.admin;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AdminRepository extends JpaRepository<Admin, String>, JpaSpecificationExecutor<Admin> {

    Optional<Admin> findByLoginId(String loginId);

    @EntityGraph(attributePaths = {"adminRoles", "adminRoles.role"})
    Optional<Admin> findWithRolesById(String id);

    @EntityGraph(attributePaths = {"adminRoles", "adminRoles.role"})
    @Query("SELECT a FROM Admin a WHERE a.loginId = :loginId")
    Optional<Admin> findWithRolesByLoginId(String loginId);

    @Modifying
    @Query("UPDATE Admin e SET e.isDeleted = true, e.deletedAt = CURRENT_TIMESTAMP, e.deletedBy = :deletedBy WHERE e.id IN (:adminIds)")
    void softDeleteAll(String deletedBy, List<String> adminIds);

    @Modifying
    @Query("UPDATE Admin e SET e.loginFailCount = :failCnt WHERE e.id = :id")
    void updateLoginFailCnt(String id, Integer failCnt);

    @Modifying
    @Query("UPDATE Admin e SET e.accountLock = :accountLock WHERE e.id = :id")
    void updateAccountLocked(String id, boolean accountLock);
}
