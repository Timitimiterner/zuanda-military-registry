package com.zuanda.common.dto;

import com.zuanda.common.enums.EquipmentCondition;
import com.zuanda.common.enums.EquipmentType;
import java.util.Objects;

public class EquipmentDto {
    private Long id;
    private String serialNumber;
    private String name;
    private EquipmentType type;
    private EquipmentCondition condition;

    private Long unitId;
    private String unitNumber;

    private Long assignedToId;
    private String assignedToName;

    public EquipmentDto() {
    }

    public EquipmentDto(Long id, String serialNumber, String name, EquipmentType type,
                        EquipmentCondition condition, Long unitId, String unitNumber,
                        Long assignedToId, String assignedToName) {
        this.id = id;
        this.serialNumber = serialNumber;
        this.name = name;
        this.type = type;
        this.condition = condition;
        this.unitId = unitId;
        this.unitNumber = unitNumber;
        this.assignedToId = assignedToId;
        this.assignedToName = assignedToName;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getSerialNumber() { return serialNumber; }
    public void setSerialNumber(String serialNumber) { this.serialNumber = serialNumber; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public EquipmentType getType() { return type; }
    public void setType(EquipmentType type) { this.type = type; }

    public EquipmentCondition getCondition() { return condition; }
    public void setCondition(EquipmentCondition condition) { this.condition = condition; }

    public Long getUnitId() { return unitId; }
    public void setUnitId(Long unitId) { this.unitId = unitId; }

    public String getUnitNumber() { return unitNumber; }
    public void setUnitNumber(String unitNumber) { this.unitNumber = unitNumber; }

    public Long getAssignedToId() { return assignedToId; }
    public void setAssignedToId(Long assignedToId) { this.assignedToId = assignedToId; }

    public String getAssignedToName() { return assignedToName; }
    public void setAssignedToName(String assignedToName) { this.assignedToName = assignedToName; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof EquipmentDto that)) return false;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }
}
