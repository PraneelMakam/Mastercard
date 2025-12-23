package MasterCard.Mastercard.repository;

import MasterCard.Mastercard.model.CaseAssignmentEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CaseAssignmentRepository extends JpaRepository<CaseAssignmentEntity, Long> {

    List<CaseAssignmentEntity> findByCaseEntity_IdOrderByAssignedAtAsc(Long caseId);

    List<CaseAssignmentEntity> findByAssignedTo_Id(Long userId);
}
