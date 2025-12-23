package MasterCard.Mastercard.repository;

import MasterCard.Mastercard.model.CaseNoteEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
public interface CaseNoteRepository extends JpaRepository<CaseNoteEntity, Long> {

    List<CaseNoteEntity> findByCaseEntity_IdOrderByCreatedAtAsc(Long caseId);
}
