package app.recycle.domain.user;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface UserRoleRepository extends JpaRepository<UserRole, String> {

    @Modifying
    @Query("UPDATE UserRole ur SET ur.isDeleted = true, ur.deletedAt = CURRENT_TIMESTAMP, ur.deletedBy = :deletedBy WHERE ur.user.id = :userId")
    void softDeleteByUserId(String deletedBy, String userId);
}
