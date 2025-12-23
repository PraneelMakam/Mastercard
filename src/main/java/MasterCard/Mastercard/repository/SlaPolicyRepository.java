package MasterCard.Mastercard.repository;

import MasterCard.Mastercard.model.SlaPolicyEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface SlaPolicyRepository extends JpaRepository<SlaPolicyEntity, Long> {

    Optional<SlaPolicyEntity> findByName(String name);
}