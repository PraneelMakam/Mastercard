package MasterCard.Mastercard.repository;

import MasterCard.Mastercard.model.CaseAttachmentEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CaseAttachmentRepository extends JpaRepository<CaseAttachmentEntity, Long> {

    List<CaseAttachmentEntity> findByCaseEntity_Id(Long caseId);
}
