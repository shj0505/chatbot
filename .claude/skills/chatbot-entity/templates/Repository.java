package app.recycle.domain.{{featureName}};

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * {{EntityName}} Repository
 * - 단순 CRUD: JpaRepository 기본 메서드 활용
 * - 동적 조건 조회: JpaSpecificationExecutor 활용
 * - 복잡한 집계/조인: MyBatis Mapper로 분리
 */
@Repository
public interface {{EntityName}}Repository
        extends JpaRepository<{{EntityName}}, Long>, JpaSpecificationExecutor<{{EntityName}}> {

    // 예시: 코드로 단건 조회
    // Optional<{{EntityName}}> findByCode(String code);

    // 예시: 특정 상태 목록 조회
    // List<{{EntityName}}> findByStatusOrderBySortOrderAsc({{EnumName}} status);

    // 예시: 소프트 삭제 (단건)
    // @Modifying
    // @Query("UPDATE {{EntityName}} e SET e.isDeleted = true, e.deletedAt = CURRENT_TIMESTAMP, e.deletedBy = :deletedBy WHERE e.id = :id")
    // void softDeleteById(Long id, String deletedBy);

    // 예시: 소프트 삭제 (다건)
    @Modifying
    @Query("UPDATE {{EntityName}} e SET e.isDeleted = true, e.deletedAt = CURRENT_TIMESTAMP, e.deletedBy = :deletedBy WHERE e.id IN :ids")
    void softDeleteAllByIds(String deletedBy, List<Long> ids);
}
