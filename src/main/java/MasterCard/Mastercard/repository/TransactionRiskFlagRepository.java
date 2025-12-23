package MasterCard.Mastercard.repository;

import MasterCard.Mastercard.model.TransactionRiskFlagEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TransactionRiskFlagRepository extends JpaRepository<TransactionRiskFlagEntity, Long> {

    List<TransactionRiskFlagEntity> findByTransaction_Id(Long transactionId);

    List<TransactionRiskFlagEntity> findByFlagCode(String flagCode);
}