package com.zuanda.common.dto;

import com.zuanda.common.enums.MilitaryBranch;
import java.util.Objects;

public class MilitaryUnitDto {
    private Long id;
    private String unitNumber;
    private String name;
    private String location;
    private MilitaryBranch branch;

    public MilitaryUnitDto() {
    }

    public MilitaryUnitDto(Long id, String unitNumber, String name, String location, MilitaryBranch branch) {
        this.id = id;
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

    @Override
    public String toString() {
        if (unitNumber == null && name == null) return "";
        return unitNumber + " — " + name;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof MilitaryUnitDto that)) return false;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }
}
