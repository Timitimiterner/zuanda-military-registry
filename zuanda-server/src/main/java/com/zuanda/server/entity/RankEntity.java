package com.zuanda.server.entity;

import com.zuanda.common.enums.RankCategory;
import jakarta.persistence.*;

@Entity
@Table(name = "ranks")
public class RankEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 100)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private RankCategory category;

    @Column(name = "hierarchy_level", nullable = false, unique = true)
    private int hierarchyLevel;

    @Column(name = "base_salary", nullable = false)
    private double baseSalary;

    public RankEntity() {
    }

    public RankEntity(String name, RankCategory category, int hierarchyLevel, double baseSalary) {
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
}
