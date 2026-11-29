package ma.amrani.catalogservice.services;

import lombok.RequiredArgsConstructor;
import ma.amrani.catalogservice.dtos.CategoryRequest;
import ma.amrani.catalogservice.entities.Category;
import ma.amrani.catalogservice.repositories.CategoryRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CategoryService {
    private final CategoryRepository categoryRepository;

    @Transactional
    public Category addCategory(CategoryRequest request){
        Category category = new Category();
        category.setName(request.name());
        category.setSlug(request.slug());
        if(request.parentId()!=null){
            Category parent = categoryRepository.findById(request.parentId())
                    .orElseThrow(() -> new RuntimeException("Parent Category Not Found"));
            category.setParent(parent);
        }
        return categoryRepository.save(category);
    }
}
