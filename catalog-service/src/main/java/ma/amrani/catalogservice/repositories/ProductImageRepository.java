package ma.amrani.catalogservice.repositories;

import ma.amrani.catalogservice.entities.ProductImage;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface ProductImageRepository extends JpaRepository<ProductImage, UUID> {
}
