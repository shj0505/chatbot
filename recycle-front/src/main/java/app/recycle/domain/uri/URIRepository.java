package app.recycle.domain.uri;

import app.recycle.core.enums.AppType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface URIRepository extends JpaRepository<URI, String> {

    List<URI> findAllByAppType(AppType appType);

    Optional<URI> findByAppTypeAndParentIdIsNull(AppType appType);

    @Modifying
    @Query("DELETE FROM URI u WHERE u.appType = :appType")
    void deleteAllByAppType(AppType appType);
}
