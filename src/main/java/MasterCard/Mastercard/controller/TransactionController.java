package MasterCard.Mastercard.controller;

import MasterCard.Mastercard.model.TransactionEntity;
import MasterCard.Mastercard.repository.TransactionRepository;
import MasterCard.Mastercard.service.TransactionService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.OffsetDateTime;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/transactions")
public class TransactionController {

    private final TransactionRepository transactionRepository;   // for simple reads
    private final TransactionService transactionService;         // for ingestion/scoring

    public TransactionController(TransactionRepository transactionRepository,
                                 TransactionService transactionService) {
        this.transactionRepository = transactionRepository;
        this.transactionService = transactionService;
    }

    @GetMapping("/{id}")
    public ResponseEntity<TransactionEntity> getTransactionById(@PathVariable Long id) {
        Optional<TransactionEntity> opt = transactionRepository.findById(id);
        return opt.map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @GetMapping
    public ResponseEntity<List<TransactionEntity>> searchTransactions(
            @RequestParam(required = false) String cardToken,
            @RequestParam(required = false) String from,
            @RequestParam(required = false) String to,
            @RequestParam(required = false, defaultValue = "false") boolean onlyPotentialFraud
    ) {
        if (cardToken != null) {
            return ResponseEntity.ok(transactionRepository.findByCardToken(cardToken));
        }

        if (onlyPotentialFraud) {
            return ResponseEntity.ok(transactionRepository.findByIsPotentialFraudTrue());
        }

        if (from != null && to != null) {
            try {
                OffsetDateTime fromTs = OffsetDateTime.parse(from);
                OffsetDateTime toTs = OffsetDateTime.parse(to);
                return ResponseEntity.ok(transactionRepository.findByTxnTimestampBetween(fromTs, toTs));
            } catch (DateTimeParseException ex) {
                return ResponseEntity.badRequest().build();
            }
        }

        return ResponseEntity.ok(List.of()); // or transactionRepository.findAll() with pagination
    }

    // Complex workflow → use service
    @PostMapping("/ingest")
    public ResponseEntity<TransactionEntity> ingestTransaction(
            @RequestBody TransactionIngestRequest request
    ) {
        // TODO: map DTO to TransactionEntity (cardholder/merchant lookup, etc.)
        // TransactionEntity entity = ...
        // TransactionEntity scored = transactionService.ingestAndScore(entity);
        // return ResponseEntity.ok(scored);
        return ResponseEntity.ok().build();
    }

    // DTO for ingestion
    public static class TransactionIngestRequest {
        private String externalTxnId;
        private Long cardholderId;
        private Long merchantId;
        private String cardToken;
        private String currency;
        private String channel;
        private String status;
        private String txnTimestamp; // ISO string
        private String amount;

        // getters & setters
        public String getExternalTxnId() { return externalTxnId; }
        public void setExternalTxnId(String externalTxnId) { this.externalTxnId = externalTxnId; }
        public Long getCardholderId() { return cardholderId; }
        public void setCardholderId(Long cardholderId) { this.cardholderId = cardholderId; }
        public Long getMerchantId() { return merchantId; }
        public void setMerchantId(Long merchantId) { this.merchantId = merchantId; }
        public String getCardToken() { return cardToken; }
        public void setCardToken(String cardToken) { this.cardToken = cardToken; }
        public String getCurrency() { return currency; }
        public void setCurrency(String currency) { this.currency = currency; }
        public String getChannel() { return channel; }
        public void setChannel(String channel) { this.channel = channel; }
        public String getStatus() { return status; }
        public void setStatus(String status) { this.status = status; }
        public String getTxnTimestamp() { return txnTimestamp; }
        public void setTxnTimestamp(String txnTimestamp) { this.txnTimestamp = txnTimestamp; }
        public String getAmount() { return amount; }
        public void setAmount(String amount) { this.amount = amount; }
    }
}
