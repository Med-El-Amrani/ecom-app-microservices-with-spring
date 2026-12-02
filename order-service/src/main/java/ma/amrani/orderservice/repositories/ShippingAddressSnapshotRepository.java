package ma.amrani.orderservice.repositories;

import ma.amrani.orderservice.entities.ShippingAddressSnapshot;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface ShippingAddressSnapshotRepository extends JpaRepository<ShippingAddressSnapshot, UUID> {
}
