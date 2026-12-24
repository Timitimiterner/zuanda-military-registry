package com.zuanda.common.dto;

import com.zuanda.common.enums.RankCategory;
import java.util.Objects;

public class RankDto {
    private Long id;
    private String name;
    private RankCategory category;
    private int hierarchyLevel;
    private double baseSalary;

    public RankDto() {
    }

    public RankDto(Long id, String name, RankCategory category, int hierarchyLevel, double baseSalary) {
        this.id = id;
        this.name = name;
        this.category = category;
        this.hierarchyLevel = hierarchyLevel;
        this.baseSalary = baseSalary;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public RankCategory getCategory() { return category; }
    public void setCategory(RankCategory category) { this.category = category; }

    public int getHierarchyLevel() { return hierarchyLevel; }
    public void setHierarchyLevel(int hierarchyLevel) { this.hierarchyLevel = hierarchyLevel; }

    public double getBaseSalary() { return baseSalary; }
    public void setBaseSalary(double baseSalary) { this.baseSalary = baseSalary; }

    @Override
    public String toString() {
        return name != null ? name : "";
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof RankDto that)) return false;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }
}
