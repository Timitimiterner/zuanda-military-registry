package com.zuanda.server.entity;

import com.zuanda.common.enums.EquipmentCondition;
import com.zuanda.common.enums.EquipmentType;
import jakarta.persistence.*;

@Entity
@Table(name = "equipment")
public class EquipmentEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "serial_number", nullable = false, unique = true, length = 80)
    private String serialNumber;

    @Column(nullable = false, length = 150)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private EquipmentType type;

    @Enumerated(EnumType.STRING)
    @Column(name = "item_condition", nullable = false, length = 30)
    private EquipmentCondition condition;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "unit_id", nullable = false, foreignKey = @ForeignKey(name = "fk_equipment_unit"))
    private MilitaryUnitEntity unit;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "assigned_to_id", foreignKey = @ForeignKey(name = "fk_equipment_serviceman"))
    private ServicemanEntity assignedTo;

    public EquipmentEntity() {
    }

    public EquipmentEntity(String serialNumber, String name, EquipmentType type,
                           EquipmentCondition condition, MilitaryUnitEntity unit,
                           ServicemanEntity assignedTo) {
        this.serialNumber = serialNumber;
        this.name = name;
        this.type = type;
        this.condition = condition;
        this.unit = unit;
        this.assignedTo = assignedTo;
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

    public MilitaryUnitEntity getUnit() { return unit; }
    public void setUnit(MilitaryUnitEntity unit) { this.unit = unit; }

    public ServicemanEntity getAssignedTo() { return assignedTo; }
    public void setAssignedTo(ServicemanEntity assignedTo) { this.assignedTo = assignedTo; }
}
