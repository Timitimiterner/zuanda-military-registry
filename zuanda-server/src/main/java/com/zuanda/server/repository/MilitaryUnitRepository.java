package com.zuanda.server.repository;

import com.zuanda.server.entity.MilitaryUnitEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface MilitaryUnitRepository extends JpaRepository<MilitaryUnitEntity, Long> {
    boolean existsByUnitNumberIgnoreCase(String unitNumber);
    boolean existsByUnitNumberIgnoreCaseAndIdNot(String unitNumber, Long id);
    List<MilitaryUnitEntity> findAllByOrderByUnitNumberAsc();
}
