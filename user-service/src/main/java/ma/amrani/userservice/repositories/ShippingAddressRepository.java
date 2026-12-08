package ma.amrani.userservice.repositories;

import ma.amrani.userservice.entities.PaymentMethod;
import ma.amrani.userservice.entities.ShippingAddress;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ShippingAddressRepository extends JpaRepository<ShippingAddress, UUID> {
    List<ShippingAddress> findByUserProfileId(UUID profileId);
    Optional<ShippingAddress> findByUserProfileIdAndIsDefaultTrue(UUID profileId);
}
