package MasterCard.Mastercard.repository;

import MasterCard.Mastercard.model.UserRoleEntity;
import MasterCard.Mastercard.model.UserRoleEntity.UserRoleId;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface UserRoleRepository extends JpaRepository<UserRoleEntity, UserRoleId> {

    List<UserRoleEntity> findByUserId(Long userId);

    List<UserRoleEntity> findByRoleId(Long roleId);
}
