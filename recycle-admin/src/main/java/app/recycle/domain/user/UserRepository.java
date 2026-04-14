package app.recycle.domain.user;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, String>, JpaSpecificationExecutor<User> {

    Optional<User> findByEmail(String email);

    @EntityGraph(attributePaths = {"userRoles", "userRoles.role"})
    Optional<User> findWithRolesById(String id);

    @EntityGraph(attributePaths = {"userRoles", "userRoles.role"})
    @Query("SELECT u FROM User u WHERE u.email = :email")
    Optional<User> findWithRolesByEmail(String email);

    @Modifying
    @Query("UPDATE User e SET e.isDeleted = true, e.deletedAt = CURRENT_TIMESTAMP, e.deletedBy = :deletedBy WHERE e.id IN (:ids)")
    void softDeleteAll(String deletedBy, List<String> ids);

    @Modifying
    @Query("UPDATE User e SET e.loginFailCnt = :failCnt WHERE e.id = :id")
    void updateLoginFailCnt(String id, Integer failCnt);

    @Modifying
    @Query("UPDATE User e SET e.accountLocked = :accountLocked WHERE e.id = :id")
    void updateAccountLocked(String id, boolean accountLocked);
}
