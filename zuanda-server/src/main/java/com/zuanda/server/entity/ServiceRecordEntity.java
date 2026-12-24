package com.zuanda.server.entity;

import com.zuanda.common.enums.ServiceRecordType;
import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "service_records")
public class ServiceRecordEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "order_number", nullable = false, unique = true, length = 80)
    private String orderNumber;

    @Column(name = "order_date", nullable = false)
    private LocalDate orderDate;

    @Enumerated(EnumType.STRING)
    @Column(name = "record_type", nullable = false, length = 30)
    private ServiceRecordType recordType;

    @Column(nullable = false, length = 1000)
    private String description;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "serviceman_id", nullable = false, foreignKey = @ForeignKey(name = "fk_record_serviceman"))
    private ServicemanEntity serviceman;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "target_rank_id", foreignKey = @ForeignKey(name = "fk_record_target_rank"))
    private RankEntity targetRank;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "target_unit_id", foreignKey = @ForeignKey(name = "fk_record_target_unit"))
    private MilitaryUnitEntity targetUnit;

    public ServiceRecordEntity() {
    }

    public ServiceRecordEntity(String orderNumber, LocalDate orderDate, ServiceRecordType recordType,
                               String description, ServicemanEntity serviceman,
                               RankEntity targetRank, MilitaryUnitEntity targetUnit) {
        this.orderNumber = orderNumber;
        this.orderDate = orderDate;
        this.recordType = recordType;
        this.description = description;
        this.serviceman = serviceman;
        this.targetRank = targetRank;
        this.targetUnit = targetUnit;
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

    public ServicemanEntity getServiceman() { return serviceman; }
    public void setServiceman(ServicemanEntity serviceman) { this.serviceman = serviceman; }

    public RankEntity getTargetRank() { return targetRank; }
    public void setTargetRank(RankEntity targetRank) { this.targetRank = targetRank; }

    public MilitaryUnitEntity getTargetUnit() { return targetUnit; }
    public void setTargetUnit(MilitaryUnitEntity targetUnit) { this.targetUnit = targetUnit; }
}
