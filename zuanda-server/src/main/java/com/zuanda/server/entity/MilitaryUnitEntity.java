package com.zuanda.server.entity;

import com.zuanda.common.enums.MilitaryBranch;
import jakarta.persistence.*;

@Entity
@Table(name = "military_units")
public class MilitaryUnitEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "unit_number", nullable = false, unique = true, length = 50)
    private String unitNumber;

    @Column(nullable = false, length = 150)
    private String name;

    @Column(nullable = false, length = 150)
    private String location;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 40)
    private MilitaryBranch branch;

    public MilitaryUnitEntity() {
    }

    public MilitaryUnitEntity(String unitNumber, String name, String location, MilitaryBranch branch) {
        this.unitNumber = unitNumber;
        this.name = name;
        this.location = location;
        this.branch = branch;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getUnitNumber() { return unitNumber; }
    public void setUnitNumber(String unitNumber) { this.unitNumber = unitNumber; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }

    public MilitaryBranch getBranch() { return branch; }
    public void setBranch(MilitaryBranch branch) { this.branch = branch; }
}
