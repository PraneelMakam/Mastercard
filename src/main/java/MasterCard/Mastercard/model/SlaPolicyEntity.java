package MasterCard.Mastercard.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Entity
@Table(name = "sla_policies")
public class SlaPolicyEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "name", nullable = false, length = 100)
    private String name;

    @Column(name = "description", length = 255)
    private String description;

    @Column(name = "target_time_hours", nullable = false, precision = 6, scale = 2)
    private BigDecimal targetTimeHours;

    @Column(name = "applies_to_case_type", length = 50)
    private String appliesToCaseType;

    @Column(name = "applies_to_severity")
    private Short appliesToSeverity;

    @Column(name = "created_at", nullable = false)
    private OffsetDateTime createdAt = OffsetDateTime.now();

    @Column(name = "updated_at", nullable = false)
    private OffsetDateTime updatedAt = OffsetDateTime.now();

    public SlaPolicyEntity() {
    }

    public SlaPolicyEntity(String name, BigDecimal targetTimeHours) {
        this.name = name;
        this.targetTimeHours = targetTimeHours;
    }

    // getters/setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public BigDecimal getTargetTimeHours() {
        return targetTimeHours;
    }

    public void setTargetTimeHours(BigDecimal targetTimeHours) {
        this.targetTimeHours = targetTimeHours;
    }

    public String getAppliesToCaseType() {
        return appliesToCaseType;
    }

    public void setAppliesToCaseType(String appliesToCaseType) {
        this.appliesToCaseType = appliesToCaseType;
    }

    public Short getAppliesToSeverity() {
        return appliesToSeverity;
    }

    public void setAppliesToSeverity(Short appliesToSeverity) {
        this.appliesToSeverity = appliesToSeverity;
    }

    public OffsetDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(OffsetDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public OffsetDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(OffsetDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}
