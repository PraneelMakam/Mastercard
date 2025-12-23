package MasterCard.Mastercard.repository;

import MasterCard.Mastercard.model.FraudRuleEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface FraudRuleRepository extends JpaRepository<FraudRuleEntity, Long> {

    Optional<FraudRuleEntity> findByRuleCode(String ruleCode);

    List<FraudRuleEntity> findByIsActiveTrue();
}