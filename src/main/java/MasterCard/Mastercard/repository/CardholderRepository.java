package MasterCard.Mastercard.repository;

import MasterCard.Mastercard.model.CardholderEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CardholderRepository extends JpaRepository<CardholderEntity, Long> {

    Optional<CardholderEntity> findByCustomerReference(String customerReference);

    List<CardholderEntity> findByNameContainingIgnoreCase(String name);
}