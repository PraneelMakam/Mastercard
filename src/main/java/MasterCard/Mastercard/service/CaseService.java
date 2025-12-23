package MasterCard.Mastercard.service;

import MasterCard.Mastercard.model.CaseEntity;
import MasterCard.Mastercard.model.TransactionEntity;

import java.util.Optional;

public interface CaseService {

    Optional<CaseEntity> findById(Long id);

    CaseEntity openCaseFromTransaction(TransactionEntity transaction,
                                       String caseType,
                                       Short priority);

    CaseEntity changeStatus(Long caseId,
                            String newStatus,
                            String comment);

    CaseEntity assignCase(Long caseId,
                          Long assigneeUserId,
                          Long assignedByUserId,
                          String comment);

    void addNote(Long caseId,
                 Long authorUserId,
                 String text,
                 String visibility);
}
