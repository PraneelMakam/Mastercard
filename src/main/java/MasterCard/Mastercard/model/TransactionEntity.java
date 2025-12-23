package MasterCard.Mastercard.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Entity
@Table(name = "transactions")
public class TransactionEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "external_txn_id", nullable = false, unique = true, length = 100)
    private String externalTxnId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cardholder_id", nullable = false)
    private CardholderEntity cardholder;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "merchant_id", nullable = false)
    private MerchantEntity merchant;

    @Column(name = "card_token", nullable = false, length = 200)
    private String cardToken;

    @Column(name = "amount", nullable = false, precision = 12, scale = 2)
    private BigDecimal amount;

    @Column(name = "currency", nullable = false, length = 3)
    private String currency;

    @Column(name = "txn_timestamp", nullable = false)
    private OffsetDateTime txnTimestamp;

    @Column(name = "channel", length = 30)
    private String channel;

    @Column(name = "status", length = 30)
    private String status;

    @Column(name = "fraud_score", precision = 5, scale = 2)
    private BigDecimal fraudScore;

    @Column(name = "fraud_model_version", length = 50)
    private String fraudModelVersion;

    @Column(name = "is_potential_fraud", nullable = false)
    private Boolean isPotentialFraud = Boolean.FALSE;

    @Column(name = "created_at", nullable = false)
    private OffsetDateTime createdAt = OffsetDateTime.now();

    public TransactionEntity() {
    }

    public TransactionEntity(String externalTxnId, CardholderEntity cardholder, MerchantEntity merchant) {
        this.externalTxnId = externalTxnId;
        this.cardholder = cardholder;
        this.merchant = merchant;
    }

    // getters/setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getExternalTxnId() {
        return externalTxnId;
    }

    public void setExternalTxnId(String externalTxnId) {
        this.externalTxnId = externalTxnId;
    }

    public CardholderEntity getCardholder() {
        return cardholder;
    }

    public void setCardholder(CardholderEntity cardholder) {
        this.cardholder = cardholder;
    }

    public MerchantEntity getMerchant() {
        return merchant;
    }

    public void setMerchant(MerchantEntity merchant) {
        this.merchant = merchant;
    }

    public String getCardToken() {
        return cardToken;
    }

    public void setCardToken(String cardToken) {
        this.cardToken = cardToken;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public String getCurrency() {
        return currency;
    }

    public void setCurrency(String currency) {
        this.currency = currency;
    }

    public OffsetDateTime getTxnTimestamp() {
        return txnTimestamp;
    }

    public void setTxnTimestamp(OffsetDateTime txnTimestamp) {
        this.txnTimestamp = txnTimestamp;
    }

    public String getChannel() {
        return channel;
    }

    public void setChannel(String channel) {
        this.channel = channel;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public BigDecimal getFraudScore() {
        return fraudScore;
    }

    public void setFraudScore(BigDecimal fraudScore) {
        this.fraudScore = fraudScore;
    }

    public String getFraudModelVersion() {
        return fraudModelVersion;
    }

    public void setFraudModelVersion(String fraudModelVersion) {
        this.fraudModelVersion = fraudModelVersion;
    }

    public Boolean getIsPotentialFraud() {
        return isPotentialFraud;
    }

    public void setIsPotentialFraud(Boolean isPotentialFraud) {
        this.isPotentialFraud = isPotentialFraud;
    }

    public OffsetDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(OffsetDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
