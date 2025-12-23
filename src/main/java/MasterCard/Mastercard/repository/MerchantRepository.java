package MasterCard.Mastercard.repository;

import MasterCard.Mastercard.model.MerchantEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface MerchantRepository extends JpaRepository<MerchantEntity, Long> {

    Optional<MerchantEntity> findByMerchantIdExternal(String merchantIdExternal);

    List<MerchantEntity> findByNameContainingIgnoreCase(String name);

    List<MerchantEntity> findByCountry(String country);
}
