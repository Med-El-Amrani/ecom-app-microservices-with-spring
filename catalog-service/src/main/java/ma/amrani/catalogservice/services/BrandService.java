package ma.amrani.catalogservice.services;

import lombok.RequiredArgsConstructor;
import ma.amrani.catalogservice.dtos.BrandRequest;
import ma.amrani.catalogservice.dtos.BrandResponse;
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
    private final BrandRepository brandRepository;

    @Transactional
    public BrandResponse addBrand(BrandRequest request) {
        Brand brand = new Brand();
        brand.setName(request.name());
        Brand saved = brandRepository.save(brand);
        return toResponse(saved);
    }

    public Page<BrandResponse> getBrands(String search, Pageable pageable) {
        if (search != null && !search.isBlank()) {
            return brandRepository.findByNameContainingIgnoreCase(search, pageable).map(this::toResponse);
        }
        return brandRepository.findAll(pageable).map(this::toResponse);
    }

    public BrandResponse getBrandById(Long id) {
        Brand brand = brandRepository.findById(id)
                .orElseThrow(() -> new BrandNotFoundException("Brand Not Found: " + id));
        return toResponse(brand);
    }

    private BrandResponse toResponse(Brand brand) {
        return new BrandResponse(brand.getId(), brand.getName());
    }
}
