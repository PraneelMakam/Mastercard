package MasterCard.Mastercard.model;

import jakarta.persistence.*;
import java.io.Serializable;
import java.time.OffsetDateTime;
import java.util.Objects;

@Entity
@Table(name = "case_transactions")
@IdClass(CaseTransactionEntity.CaseTransactionId.class)
public class CaseTransactionEntity {

    @Id
    @Column(name = "case_id")
    private Long caseId;

    @Id
    @Column(name = "transaction_id")
    private Long transactionId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "case_id", insertable = false, updatable = false)
    private CaseEntity caseEntity;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "transaction_id", insertable = false, updatable = false)
    private TransactionEntity transaction;

    @Column(name = "link_type", length = 50)
    private String linkType;

    @Column(name = "created_at", nullable = false)
    private OffsetDateTime createdAt = OffsetDateTime.now();

    public CaseTransactionEntity() {
    }

    public CaseTransactionEntity(Long caseId, Long transactionId) {
        this.caseId = caseId;
        this.transactionId = transactionId;
    }

    // getters/setters
    public Long getCaseId() {
        return caseId;
    }

    public void setCaseId(Long caseId) {
        this.caseId = caseId;
    }

    public Long getTransactionId() {
        return transactionId;
    }

    public void setTransactionId(Long transactionId) {
        this.transactionId = transactionId;
    }

    public CaseEntity getCaseEntity() {
        return caseEntity;
    }

    public void setCaseEntity(CaseEntity caseEntity) {
        this.caseEntity = caseEntity;
    }

    public TransactionEntity getTransaction() {
        return transaction;
    }

    public void setTransaction(TransactionEntity transaction) {
        this.transaction = transaction;
    }

    public String getLinkType() {
        return linkType;
    }

    public void setLinkType(String linkType) {
        this.linkType = linkType;
    }

    public OffsetDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(OffsetDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public static class CaseTransactionId implements Serializable {
        private Long caseId;
        private Long transactionId;

        public CaseTransactionId() {
        }

        public CaseTransactionId(Long caseId, Long transactionId) {
            this.caseId = caseId;
            this.transactionId = transactionId;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof CaseTransactionId that)) return false;
            return Objects.equals(caseId, that.caseId) &&
                    Objects.equals(transactionId, that.transactionId);
        }

        @Override
        public int hashCode() {
            return Objects.hash(caseId, transactionId);
        }
    }
}
