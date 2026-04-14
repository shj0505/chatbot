package app.recycle.domain.uri;

import app.recycle.core.enums.AppType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface UriRoleRepository extends JpaRepository<UriRole, String> {

    @Modifying
    @Query("UPDATE UriRole e SET e.isDeleted = true, e.deletedAt = CURRENT_TIMESTAMP, e.deletedBy = :deletedBy WHERE e.uri.id = :uriId")
    void softDeleteByUriId(String deletedBy, String uriId);

    @Modifying
    @Query("DELETE FROM UriRole e WHERE e.uri.appType = :appType")
    void deleteAllByAppType(AppType appType);
}
