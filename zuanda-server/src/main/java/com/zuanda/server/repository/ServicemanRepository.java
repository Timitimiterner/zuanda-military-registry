package com.zuanda.server.repository;

import com.zuanda.server.entity.ServicemanEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ServicemanRepository extends JpaRepository<ServicemanEntity, Long> {
    boolean existsByPersonalNumberIgnoreCase(String personalNumber);
    boolean existsByPersonalNumberIgnoreCaseAndIdNot(String personalNumber, Long id);
    boolean existsByRankId(Long rankId);
    boolean existsByUnitId(Long unitId);
    long countByRankId(Long rankId);
    long countByUnitId(Long unitId);
}
