package MasterCard.Mastercard.model;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

public class FraudEvent {
    private String transactionId;
    private BigDecimal fraudScore;
    private String caseType;
    private Short priority;
    private OffsetDateTime timestamp;
    
    public FraudEvent() {
        this.timestamp = OffsetDateTime.now();
    }
    
    public FraudEvent(String transactionId, BigDecimal fraudScore, String caseType, Short priority) {
        this.transactionId = transactionId;
        this.fraudScore = fraudScore;
        this.caseType = caseType;
        this.priority = priority;
        this.timestamp = OffsetDateTime.now();
    }
    
    // Getters and Setters
    public String getTransactionId() {
        return transactionId;
    }
    
    public void setTransactionId(String transactionId) {
        this.transactionId = transactionId;
    }
    
    public BigDecimal getFraudScore() {
        return fraudScore;
    }
    
    public void setFraudScore(BigDecimal fraudScore) {
        this.fraudScore = fraudScore;
    }
    
    public String getCaseType() {
        return caseType;
    }
    
    public void setCaseType(String caseType) {
        this.caseType = caseType;
    }
    
    public Short getPriority() {
        return priority;
    }
    
    public void setPriority(Short priority) {
        this.priority = priority;
    }
    
    public OffsetDateTime getTimestamp() {
        return timestamp;
    }
    
    public void setTimestamp(OffsetDateTime timestamp) {
        this.timestamp = timestamp;
    }
}

