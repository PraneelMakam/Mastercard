package MasterCard.Mastercard.kafka;

import MasterCard.Mastercard.model.FraudEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
public class FraudEventProducer {
    
    private static final Logger logger = LoggerFactory.getLogger(FraudEventProducer.class);
    private static final String TOPIC = "fraud-events";
    
    private final KafkaTemplate<String, FraudEvent> kafkaTemplate;
    
    public FraudEventProducer(KafkaTemplate<String, FraudEvent> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }
    
    public void sendFraudEvent(FraudEvent event) {
        try {
            kafkaTemplate.send(TOPIC, event.getTransactionId(), event);
            logger.info("Sent fraud event to Kafka: transactionId={}, fraudScore={}", 
                event.getTransactionId(), event.getFraudScore());
        } catch (Exception e) {
            logger.error("Failed to send fraud event to Kafka", e);
            throw new RuntimeException("Failed to send fraud event", e);
        }
    }
}

