package ma.amrani.cartservice.repositories;

import ma.amrani.cartservice.entities.Cart;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;
import java.util.Optional;

public interface CartRepository extends JpaRepository<Cart, UUID> {

    Optional<Cart> findByCustomerId(String customerId);

    @EntityGraph(attributePaths = "items")
    Optional<Cart> findWithItemsByCustomerId(String customerId);

    boolean existsByCustomerId(String customerId);

}
