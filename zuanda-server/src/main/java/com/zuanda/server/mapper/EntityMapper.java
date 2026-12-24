package com.zuanda.server.mapper;

import com.zuanda.common.dto.*;
import com.zuanda.server.entity.*;
import org.springframework.stereotype.Component;

@Component
public class EntityMapper {

    public RankDto toDto(RankEntity e) {
        return new RankDto(
                e.getId(),
                e.getName(),
                e.getCategory(),
                e.getHierarchyLevel(),
                e.getBaseSalary()
        );
    }

    public MilitaryUnitDto toDto(MilitaryUnitEntity e) {
        return new MilitaryUnitDto(
                e.getId(),
                e.getUnitNumber(),
                e.getName(),
                e.getLocation(),
                e.getBranch()
        );
    }

    public ServicemanDto toDto(ServicemanEntity e) {
        return new ServicemanDto(
                e.getId(),
                e.getPersonalNumber(),
                e.getFullName(),
                e.getBirthDate(),
                e.getEnlistmentDate(),
                e.getStatus(),
                e.getRank().getId(),
                e.getRank().getName(),
                e.getUnit().getId(),
                e.getUnit().getUnitNumber(),
                e.getUnit().getName()
        );
    }

    public EquipmentDto toDto(EquipmentEntity e) {
        ServicemanEntity owner = e.getAssignedTo();
        return new EquipmentDto(
                e.getId(),
                e.getSerialNumber(),
                e.getName(),
                e.getType(),
                e.getCondition(),
                e.getUnit().getId(),
                e.getUnit().getUnitNumber(),
                owner != null ? owner.getId() : null,
                owner != null ? owner.getFullName() + " (" + owner.getPersonalNumber() + ")" : null
        );
    }

    public ServiceRecordDto toDto(ServiceRecordEntity e) {
        RankEntity targetRank = e.getTargetRank();
        MilitaryUnitEntity targetUnit = e.getTargetUnit();
        return new ServiceRecordDto(
                e.getId(),
                e.getOrderNumber(),
                e.getOrderDate(),
                e.getRecordType(),
                e.getDescription(),
                e.getServiceman().getId(),
                e.getServiceman().getFullName() + " (" + e.getServiceman().getPersonalNumber() + ")",
                targetRank != null ? targetRank.getId() : null,
                targetRank != null ? targetRank.getName() : null,
                targetUnit != null ? targetUnit.getId() : null,
                targetUnit != null ? targetUnit.getUnitNumber() : null
        );
    }
}
