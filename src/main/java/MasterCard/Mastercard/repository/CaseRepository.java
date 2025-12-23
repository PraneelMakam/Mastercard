package MasterCard.Mastercard.repository;

import MasterCard.Mastercard.model.CaseEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

public interface CaseRepository extends JpaRepository<CaseEntity, Long> {

    Optional<CaseEntity> findByCaseNumber(String caseNumber);

    List<CaseEntity> findByStatus(String status);

    List<CaseEntity> findByCurrentAssignee_Id(Long assigneeId);

    List<CaseEntity> findByTeam_Id(Long teamId);

    List<CaseEntity> findByCreatedAtBetween(OffsetDateTime from, OffsetDateTime to);
}