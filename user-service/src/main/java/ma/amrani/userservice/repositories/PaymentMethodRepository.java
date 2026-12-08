package ma.amrani.userservice.repositories;

import ma.amrani.userservice.entities.PaymentMethod;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface PaymentMethodRepository extends JpaRepository<PaymentMethod, UUID> {
    List<PaymentMethod> findByUserProfileId(UUID profileId);
    Optional<PaymentMethod> findByUserProfileIdAndIsDefaultTrue(UUID profileId);

}
