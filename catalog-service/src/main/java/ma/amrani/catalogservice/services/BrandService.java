package ma.amrani.catalogservice.services;

import lombok.RequiredArgsConstructor;
import ma.amrani.catalogservice.dtos.BrandRequest;
import ma.amrani.catalogservice.entities.Brand;
import ma.amrani.catalogservice.repositories.BrandRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class BrandService {
    final private BrandRepository brandRepository;

    @Transactional
    public Brand addBrand(BrandRequest request){
        Brand brand = new Brand();
        brand.setName(request.name());
        return brandRepository.save(brand);
    }

    public Page<Brand> getBrands(String search, Pageable pageable) {
        if (search != null && !search.isBlank()) {
            return brandRepository.findByNameContainingIgnoreCase(search, pageable);
        }
        return brandRepository.findAll(pageable);
    }
}
