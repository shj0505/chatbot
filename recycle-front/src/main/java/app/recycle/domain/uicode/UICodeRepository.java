package app.recycle.domain.uicode;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface UICodeRepository extends JpaRepository<UICode, String> {

    List<UICode> findByParentIdOrderByOrderNoAsc(String parentId);
}
