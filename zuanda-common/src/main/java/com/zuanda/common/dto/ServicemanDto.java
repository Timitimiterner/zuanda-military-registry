package com.zuanda.common.dto;

import com.zuanda.common.enums.ServicemanStatus;
import java.time.LocalDate;
import java.util.Objects;

public class ServicemanDto {
    private Long id;
    private String personalNumber;
    private String fullName;
    private LocalDate birthDate;
    private LocalDate enlistmentDate;
    private ServicemanStatus status;

    private Long rankId;
    private String rankName;

    private Long unitId;
    private String unitNumber;
    private String unitName;

    public ServicemanDto() {
    }

    public ServicemanDto(Long id, String personalNumber, String fullName, LocalDate birthDate,
                         LocalDate enlistmentDate, ServicemanStatus status,
                         Long rankId, String rankName, Long unitId, String unitNumber, String unitName) {
        this.id = id;
        this.personalNumber = personalNumber;
        this.fullName = fullName;
        this.birthDate = birthDate;
        this.enlistmentDate = enlistmentDate;
        this.status = status;
        this.rankId = rankId;
        this.rankName = rankName;
        this.unitId = unitId;
        this.unitNumber = unitNumber;
        this.unitName = unitName;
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

    public Long getRankId() { return rankId; }
    public void setRankId(Long rankId) { this.rankId = rankId; }

    public String getRankName() { return rankName; }
    public void setRankName(String rankName) { this.rankName = rankName; }

    public Long getUnitId() { return unitId; }
    public void setUnitId(Long unitId) { this.unitId = unitId; }

    public String getUnitNumber() { return unitNumber; }
    public void setUnitNumber(String unitNumber) { this.unitNumber = unitNumber; }

    public String getUnitName() { return unitName; }
    public void setUnitName(String unitName) { this.unitName = unitName; }

    @Override
    public String toString() {
        if (id == null) return "— На складе —";
        return fullName + " (" + personalNumber + ")";
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ServicemanDto that)) return false;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }
}
