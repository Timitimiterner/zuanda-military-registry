package com.zuanda.server.repository;

import com.zuanda.server.entity.EquipmentEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EquipmentRepository extends JpaRepository<EquipmentEntity, Long> {
    boolean existsBySerialNumberIgnoreCase(String serialNumber);
    boolean existsBySerialNumberIgnoreCaseAndIdNot(String serialNumber, Long id);
    boolean existsByUnitId(Long unitId);
    boolean existsByAssignedToId(Long servicemanId);
    long countByUnitId(Long unitId);
    long countByAssignedToId(Long servicemanId);
}
