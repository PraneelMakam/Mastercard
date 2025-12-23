package MasterCard.Mastercard.repository;

import MasterCard.Mastercard.model.TransactionEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

public interface TransactionRepository extends JpaRepository<TransactionEntity, Long> {

    Optional<TransactionEntity> findByExternalTxnId(String externalTxnId);

    List<TransactionEntity> findByCardToken(String cardToken);

    List<TransactionEntity> findByIsPotentialFraudTrue();

    List<TransactionEntity> findByTxnTimestampBetween(OffsetDateTime from, OffsetDateTime to);
}