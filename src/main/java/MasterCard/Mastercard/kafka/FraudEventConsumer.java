package MasterCard.Mastercard.kafka;

import MasterCard.Mastercard.model.FraudEvent;
import MasterCard.Mastercard.model.TransactionEntity;
import MasterCard.Mastercard.repository.TransactionRepository;
import MasterCard.Mastercard.service.CaseService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class FraudEventConsumer {
    
    private static final Logger logger = LoggerFactory.getLogger(FraudEventConsumer.class);
    
    private final CaseService caseService;
    private final TransactionRepository transactionRepository;
    
    public FraudEventConsumer(CaseService caseService, TransactionRepository transactionRepository) {
        this.caseService = caseService;
        this.transactionRepository = transactionRepository;
    }
    
    @KafkaListener(topics = "fraud-events", groupId = "case-management-service")
    public void consumeFraudEvent(FraudEvent event) {
        logger.info("Received fraud event: transactionId={}, fraudScore={}", 
            event.getTransactionId(), event.getFraudScore());
        
        try {
            // Find transaction by external ID
            Optional<TransactionEntity> transactionOpt = 
                transactionRepository.findByExternalTxnId(event.getTransactionId());
            
            if (transactionOpt.isPresent() && event.getFraudScore().compareTo(java.math.BigDecimal.valueOf(0.8)) > 0) {
                TransactionEntity transaction = transactionOpt.get();
                logger.info("Creating case for high-risk transaction: {}", event.getTransactionId());
                caseService.openCaseFromTransaction(
                    transaction, 
                    event.getCaseType() != null ? event.getCaseType() : "AUTH_FRAUD",
                    event.getPriority() != null ? event.getPriority() : (short) 1
                );
            }
        } catch (Exception e) {
            logger.error("Error processing fraud event", e);
        }
    }
}

