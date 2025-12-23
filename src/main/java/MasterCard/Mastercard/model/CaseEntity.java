package MasterCard.Mastercard.model;

import jakarta.persistence.*;
import java.time.OffsetDateTime;

@Entity
@Table(name = "cases")
public class CaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "case_number", nullable = false, unique = true, length = 50)
    private String caseNumber;

    @Column(name = "priority", nullable = false)
    private Short priority; // 1,2,3

    @Column(name = "status", nullable = false, length = 30)
    private String status;  // OPEN, UNDER_REVIEW, etc.

    @Column(name = "case_type", nullable = false, length = 50)
    private String caseType;

    @Column(name = "created_at", nullable = false)
    private OffsetDateTime createdAt = OffsetDateTime.now();

    @Column(name = "updated_at", nullable = false)
    private OffsetDateTime updatedAt = OffsetDateTime.now();

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "opened_by_user_id", nullable = false)
    private UserEntity openedBy;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "current_assignee_user_id")
    private UserEntity currentAssignee;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "team_id")
    private TeamEntity team;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "sla_policy_id")
    private SlaPolicyEntity slaPolicy;

    @Column(name = "severity")
    private Short severity;

    @Column(name = "closure_reason", length = 255)
    private String closureReason;

    @Column(name = "closed_at")
    private OffsetDateTime closedAt;

    public CaseEntity() {
    }

    public CaseEntity(String caseNumber, String status, String caseType, UserEntity openedBy) {
        this.caseNumber = caseNumber;
        this.status = status;
        this.caseType = caseType;
        this.openedBy = openedBy;
    }

    // getters/setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getCaseNumber() {
        return caseNumber;
    }

    public void setCaseNumber(String caseNumber) {
        this.caseNumber = caseNumber;
    }

    public Short getPriority() {
        return priority;
    }

    public void setPriority(Short priority) {
        this.priority = priority;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getCaseType() {
        return caseType;
    }

    public void setCaseType(String caseType) {
        this.caseType = caseType;
    }

    public UserEntity getOpenedBy() {
        return openedBy;
    }

    public void setOpenedBy(UserEntity openedBy) {
        this.openedBy = openedBy;
    }

    public UserEntity getCurrentAssignee() {
        return currentAssignee;
    }

    public void setCurrentAssignee(UserEntity currentAssignee) {
        this.currentAssignee = currentAssignee;
    }

    public TeamEntity getTeam() {
        return team;
    }

    public void setTeam(TeamEntity team) {
        this.team = team;
    }

    public SlaPolicyEntity getSlaPolicy() {
        return slaPolicy;
    }

    public void setSlaPolicy(SlaPolicyEntity slaPolicy) {
        this.slaPolicy = slaPolicy;
    }

    public Short getSeverity() {
        return severity;
    }

    public void setSeverity(Short severity) {
        this.severity = severity;
    }

    public String getClosureReason() {
        return closureReason;
    }

    public void setClosureReason(String closureReason) {
        this.closureReason = closureReason;
    }

    public OffsetDateTime getClosedAt() {
        return closedAt;
    }

    public void setClosedAt(OffsetDateTime closedAt) {
        this.closedAt = closedAt;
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
