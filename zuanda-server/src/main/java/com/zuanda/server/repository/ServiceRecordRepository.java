package com.zuanda.server.repository;

import com.zuanda.server.entity.ServiceRecordEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ServiceRecordRepository extends JpaRepository<ServiceRecordEntity, Long> {
    boolean existsByOrderNumberIgnoreCase(String orderNumber);
    boolean existsByServicemanId(Long servicemanId);
    boolean existsByTargetRankId(Long rankId);
    boolean existsByTargetUnitId(Long unitId);
    long countByServicemanId(Long servicemanId);
    void deleteByServicemanId(Long servicemanId);
    List<ServiceRecordEntity> findAllByOrderByOrderDateDescIdDesc();
}
