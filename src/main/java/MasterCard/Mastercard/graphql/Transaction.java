package MasterCard.Mastercard.graphql;

public class Transaction {
    private String id;
    private String externalTxnId;
    private Double amount;
    private String currency;
    private String status;
    private Double fraudScore;
    private String cardToken;
    private String txnTimestamp;
    
    // Getters and Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    
    public String getExternalTxnId() { return externalTxnId; }
    public void setExternalTxnId(String externalTxnId) { this.externalTxnId = externalTxnId; }
    
    public Double getAmount() { return amount; }
    public void setAmount(Double amount) { this.amount = amount; }
    
    public String getCurrency() { return currency; }
    public void setCurrency(String currency) { this.currency = currency; }
    
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    
    public Double getFraudScore() { return fraudScore; }
    public void setFraudScore(Double fraudScore) { this.fraudScore = fraudScore; }
    
    public String getCardToken() { return cardToken; }
    public void setCardToken(String cardToken) { this.cardToken = cardToken; }
    
    public String getTxnTimestamp() { return txnTimestamp; }
    public void setTxnTimestamp(String txnTimestamp) { this.txnTimestamp = txnTimestamp; }
}

