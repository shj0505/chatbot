package app.recycle.domain.admin;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AdminRepository extends JpaRepository<Admin, String>, JpaSpecificationExecutor<Admin> {

    @Modifying
    @Query("UPDATE Admin e SET e.isDeleted = true, e.deletedAt = CURRENT_TIMESTAMP, e.deletedBy = :deletedBy WHERE e.id IN (:adminIds)")
    void softDeleteAll(String deletedBy, List<String> adminIds);

    @Modifying
    @Query("UPDATE Admin e SET e.loginFailCnt = :failCnt WHERE e.id = :id")
    void updateLoginFailCnt(String id, Integer failCnt);

    @Modifying
    @Query("UPDATE Admin e SET e.accountLocked = :accountLocked WHERE e.id = :id")
    void updateAccountLocked(String id, boolean accountLocked);
}
