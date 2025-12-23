package MasterCard.Mastercard.repository;

import MasterCard.Mastercard.model.CaseTransactionEntity;
import MasterCard.Mastercard.model.CaseTransactionEntity.CaseTransactionId;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CaseTransactionRepository extends JpaRepository<CaseTransactionEntity, CaseTransactionId> {

    List<CaseTransactionEntity> findByCaseId(Long caseId);

    List<CaseTransactionEntity> findByTransactionId(Long transactionId);
}
