package app.recycle.support.file;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface UploadFileRepository extends JpaRepository<UploadFile, String> {

    @Modifying
    @Query("UPDATE UploadFile e SET e.isDeleted = true, e.deletedAt = CURRENT_TIMESTAMP, e.deletedBy = :deletedBy WHERE e.id = :id")
    void softDeleteById(String deletedBy, String id);

    List<UploadFile> findByOwnerTypeAndOwnerId(String ownerType, String ownerId);

    List<UploadFile> findByOwnerTypeAndOwnerIdIn(String ownerType, List<String> ownerIds);

    @Modifying
    @Query("UPDATE UploadFile e SET e.ownerType = :ownerType, e.ownerId = :ownerId WHERE e.id IN (:ids)")
    void updateOwner(String ownerType, String ownerId, List<String> ids);

    @Modifying
    @Query("UPDATE UploadFile e SET e.isDeleted = true, e.deletedAt = CURRENT_TIMESTAMP, e.deletedBy = :deletedBy WHERE e.ownerType = :ownerType AND e.ownerId = :ownerId")
    void softDeleteByOwner(String deletedBy, String ownerType, String ownerId);
}
