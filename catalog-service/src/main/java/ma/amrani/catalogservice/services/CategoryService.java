package ma.amrani.catalogservice.services;

import lombok.RequiredArgsConstructor;
import ma.amrani.catalogservice.dtos.CategoryRequest;
import ma.amrani.catalogservice.dtos.CategoryResponse;
import ma.amrani.catalogservice.entities.Category;
import ma.amrani.catalogservice.repositories.CategoryRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CategoryService {
    private final CategoryRepository categoryRepository;

    @Transactional
    public CategoryResponse addCategory(CategoryRequest request) {
        Category category = new Category();
        category.setName(request.name());
        category.setSlug(request.slug());
        if (request.parentId() != null) {
            Category parent = categoryRepository.findById(request.parentId())
                    .orElseThrow(() -> new CategoryNotFoundException("Parent Category Not Found: " + request.parentId()));
            category.setParent(parent);
        }
        return toResponse(categoryRepository.save(category));
    }

    public Page<CategoryResponse> getCategories(String name, Pageable pageable) {
        if (name != null && !name.isBlank()) {
            return categoryRepository.findByNameContainingIgnoreCase(name, pageable).map(this::toResponse);
        }
        return categoryRepository.findAll(pageable).map(this::toResponse);
    }

    public CategoryResponse getCategoryById(Long id) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new CategoryNotFoundException("Category Not Found: " + id));
        return toResponse(category);
    }

    private CategoryResponse toResponse(Category category) {
        Long parentId = category.getParent() != null ? category.getParent().getId() : null;
        return new CategoryResponse(category.getId(), category.getName(), category.getSlug(), parentId);
    }
}
