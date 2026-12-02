package ma.amrani.catalogservice.repositories;

import ma.amrani.catalogservice.entities.Category;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CategoryRepository extends JpaRepository<Category, Long> {
    Optional<Category> findBySlug(String slug);

    Page<Category> findByNameContainingIgnoreCase(String name, Pageable pageable);
}
