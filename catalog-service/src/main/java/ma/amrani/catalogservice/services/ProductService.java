package ma.amrani.catalogservice.services;

import lombok.RequiredArgsConstructor;
import ma.amrani.catalogservice.dtos.ProductResponse;
import ma.amrani.catalogservice.entities.Product;
import ma.amrani.catalogservice.mappers.ProductMapper;
import ma.amrani.catalogservice.repositories.ProductRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class ProductService {
    private final ProductRepository productRepository;
    private final ProductMapper productMapper;

    public Page<ProductResponse> getProducts(String search, Pageable pageable){
        Page<Product> products;
        if(search != null && !search.isBlank()){
            products = productRepository.findByActiveTrueAndNameContainingIgnoreCase(search,pageable);
        }else{
            products = productRepository.findByActiveTrue(pageable);
        }
        return products.map(productMapper::toResponse);
    }

    public ProductResponse getProductBySlug(String slug){
        Product product = productRepository.findBySlugAndActiveTrue(slug).orElseThrow(
                () -> new ProductNotFoundException(
                        "Product Not Found:  " + slug
                )
        );
        return productMapper.toResponse(product);
    }

    @Transactional
    public void deactivateProduct(UUID id){
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException("Product Not Found: " + id));
        product.setActive(false);
    }
}
