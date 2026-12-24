package com.zuanda.server.entity;

import com.zuanda.common.enums.ServicemanStatus;
import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "servicemen")
public class ServicemanEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "personal_number", nullable = false, unique = true, length = 50)
    private String personalNumber;

    @Column(name = "full_name", nullable = false, length = 200)
    private String fullName;

    @Column(name = "birth_date", nullable = false)
    private LocalDate birthDate;

    @Column(name = "enlistment_date", nullable = false)
    private LocalDate enlistmentDate;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private ServicemanStatus status;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "rank_id", nullable = false, foreignKey = @ForeignKey(name = "fk_serviceman_rank"))
    private RankEntity rank;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "unit_id", nullable = false, foreignKey = @ForeignKey(name = "fk_serviceman_unit"))
    private MilitaryUnitEntity unit;

    public ServicemanEntity() {
    }

    public ServicemanEntity(String personalNumber, String fullName, LocalDate birthDate,
                            LocalDate enlistmentDate, ServicemanStatus status,
                            RankEntity rank, MilitaryUnitEntity unit) {
        this.personalNumber = personalNumber;
        this.fullName = fullName;
        this.birthDate = birthDate;
        this.enlistmentDate = enlistmentDate;
        this.status = status;
        this.rank = rank;
        this.unit = unit;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getPersonalNumber() { return personalNumber; }
    public void setPersonalNumber(String personalNumber) { this.personalNumber = personalNumber; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public LocalDate getBirthDate() { return birthDate; }
    public void setBirthDate(LocalDate birthDate) { this.birthDate = birthDate; }

    public LocalDate getEnlistmentDate() { return enlistmentDate; }
    public void setEnlistmentDate(LocalDate enlistmentDate) { this.enlistmentDate = enlistmentDate; }

    public ServicemanStatus getStatus() { return status; }
    public void setStatus(ServicemanStatus status) { this.status = status; }

    public RankEntity getRank() { return rank; }
    public void setRank(RankEntity rank) { this.rank = rank; }

    public MilitaryUnitEntity getUnit() { return unit; }
    public void setUnit(MilitaryUnitEntity unit) { this.unit = unit; }
}
