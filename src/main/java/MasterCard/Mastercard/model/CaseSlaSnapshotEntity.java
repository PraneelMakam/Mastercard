package MasterCard.Mastercard.model;

import jakarta.persistence.*;
import java.time.OffsetDateTime;

@Entity
@Table(name = "case_sla_snapshot")
public class CaseSlaSnapshotEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // 1:1 with CaseEntity
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "case_id", nullable = false, unique = true)
    private CaseEntity caseEntity;

    @Column(name = "target_resolution_timestamp", nullable = false)
    private OffsetDateTime targetResolutionTimestamp;

    @Column(name = "breached", nullable = false)
    private Boolean breached = Boolean.FALSE;

    @Column(name = "breached_at")
    private OffsetDateTime breachedAt;

    public CaseSlaSnapshotEntity() {
    }

    public CaseSlaSnapshotEntity(CaseEntity caseEntity, OffsetDateTime targetResolutionTimestamp) {
        this.caseEntity = caseEntity;
        this.targetResolutionTimestamp = targetResolutionTimestamp;
    }

    // getters/setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public CaseEntity getCaseEntity() {
        return caseEntity;
    }

    public void setCaseEntity(CaseEntity caseEntity) {
        this.caseEntity = caseEntity;
    }

    public OffsetDateTime getTargetResolutionTimestamp() {
        return targetResolutionTimestamp;
    }

    public void setTargetResolutionTimestamp(OffsetDateTime targetResolutionTimestamp) {
        this.targetResolutionTimestamp = targetResolutionTimestamp;
    }

    public Boolean getBreached() {
        return breached;
    }

    public void setBreached(Boolean breached) {
        this.breached = breached;
    }

    public OffsetDateTime getBreachedAt() {
        return breachedAt;
    }

    public void setBreachedAt(OffsetDateTime breachedAt) {
        this.breachedAt = breachedAt;
    }
}
