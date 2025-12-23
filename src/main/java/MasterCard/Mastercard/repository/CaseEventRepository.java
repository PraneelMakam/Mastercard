package MasterCard.Mastercard.repository;

import MasterCard.Mastercard.model.CaseEventEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CaseEventRepository extends JpaRepository<CaseEventEntity, Long> {

    List<CaseEventEntity> findByCaseEntity_IdOrderByEventTimestampAsc(Long caseId);
}
