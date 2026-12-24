package com.zuanda.server.repository;

import com.zuanda.server.entity.RankEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface RankRepository extends JpaRepository<RankEntity, Long> {
    boolean existsByNameIgnoreCase(String name);
    boolean existsByNameIgnoreCaseAndIdNot(String name, Long id);
    boolean existsByHierarchyLevel(int hierarchyLevel);
    boolean existsByHierarchyLevelAndIdNot(int hierarchyLevel, Long id);
    List<RankEntity> findAllByOrderByHierarchyLevelAsc();
}
