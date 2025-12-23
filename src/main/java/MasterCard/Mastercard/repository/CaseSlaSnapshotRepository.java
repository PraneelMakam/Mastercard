package MasterCard.Mastercard.repository;

import MasterCard.Mastercard.model.CaseSlaSnapshotEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CaseSlaSnapshotRepository extends JpaRepository<CaseSlaSnapshotEntity, Long> {

    Optional<CaseSlaSnapshotEntity> findByCaseEntity_Id(Long caseId);
}
