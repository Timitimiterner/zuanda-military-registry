package com.zuanda.common.dto;

import com.zuanda.common.enums.ServiceRecordType;
import java.time.LocalDate;
import java.util.Objects;

public class ServiceRecordDto {
    private Long id;
    private String orderNumber;
    private LocalDate orderDate;
    private ServiceRecordType recordType;
    private String description;

    private Long servicemanId;
    private String servicemanName;

    // Опциональные поля: заполняются при повышении или переводе
    private Long targetRankId;
    private String targetRankName;

    private Long targetUnitId;
    private String targetUnitNumber;

    public ServiceRecordDto() {
    }

    public ServiceRecordDto(Long id, String orderNumber, LocalDate orderDate,
                            ServiceRecordType recordType, String description,
                            Long servicemanId, String servicemanName,
                            Long targetRankId, String targetRankName,
                            Long targetUnitId, String targetUnitNumber) {
        this.id = id;
        this.orderNumber = orderNumber;
        this.orderDate = orderDate;
        this.recordType = recordType;
        this.description = description;
        this.servicemanId = servicemanId;
        this.servicemanName = servicemanName;
        this.targetRankId = targetRankId;
        this.targetRankName = targetRankName;
        this.targetUnitId = targetUnitId;
        this.targetUnitNumber = targetUnitNumber;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getOrderNumber() { return orderNumber; }
    public void setOrderNumber(String orderNumber) { this.orderNumber = orderNumber; }

    public LocalDate getOrderDate() { return orderDate; }
    public void setOrderDate(LocalDate orderDate) { this.orderDate = orderDate; }

    public ServiceRecordType getRecordType() { return recordType; }
    public void setRecordType(ServiceRecordType recordType) { this.recordType = recordType; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public Long getServicemanId() { return servicemanId; }
    public void setServicemanId(Long servicemanId) { this.servicemanId = servicemanId; }

    public String getServicemanName() { return servicemanName; }
    public void setServicemanName(String servicemanName) { this.servicemanName = servicemanName; }

    public Long getTargetRankId() { return targetRankId; }
    public void setTargetRankId(Long targetRankId) { this.targetRankId = targetRankId; }

    public String getTargetRankName() { return targetRankName; }
    public void setTargetRankName(String targetRankName) { this.targetRankName = targetRankName; }

    public Long getTargetUnitId() { return targetUnitId; }
    public void setTargetUnitId(Long targetUnitId) { this.targetUnitId = targetUnitId; }

    public String getTargetUnitNumber() { return targetUnitNumber; }
    public void setTargetUnitNumber(String targetUnitNumber) { this.targetUnitNumber = targetUnitNumber; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ServiceRecordDto that)) return false;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }
}
