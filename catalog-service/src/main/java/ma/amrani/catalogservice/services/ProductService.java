package ma.amrani.catalogservice.services;

import lombok.RequiredArgsConstructor;
import ma.amrani.catalogservice.dtos.ProductRequest;
import ma.amrani.catalogservice.dtos.ProductResponse;
import ma.amrani.catalogservice.dtos.UpdateStockRequest;
import ma.amrani.catalogservice.entities.*;
import ma.amrani.catalogservice.mappers.ProductMapper;
import ma.amrani.catalogservice.repositories.BrandRepository;
import ma.amrani.catalogservice.repositories.CategoryRepository;
import ma.amrani.catalogservice.repositories.ProductRepository;
import ma.amrani.catalogservice.repositories.ProductVariantRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class ProductService {
    private final ProductRepository productRepository;
    private final ProductVariantRepository productVariantRepository;
    private final CategoryRepository categoryRepository;
    private final BrandRepository brandRepository;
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

    @Transactional
    public ProductResponse addProduct(ProductRequest request){
        Category category = categoryRepository.findById(request.categoryId()).orElseThrow(
                () -> new CategoryNotFoundException("Category Not Found: " + request.categoryId())
        );

        Brand brand = brandRepository.findById(request.brandId()).orElseThrow(
                () -> new BrandNotFoundException("Brand Not Found: " + request.brandId())
        );

        Product product = new Product();
        product.setName(request.name());
        product.setDescription(request.description());
        product.setSlug(request.slug());
        product.setActive(request.active());
        product.setCategory(category);
        product.setBrand(brand);

        if(request.images() != null){
            request.images().forEach(
                    imageRequest -> {
                        ProductImage image = new ProductImage();
                        image.setUrl(imageRequest.url());
                        image.setPosition(imageRequest.position());
                        product.addImage(image);
                    }
            );
        }

        if(request.variants() != null){
            request.variants().forEach(
                    variantRequest -> {
                        ProductVariant variant = new ProductVariant();
                        variant.setSku(variantRequest.sku());
                        variant.setPrice(variantRequest.price());
                        variant.setCurrency(variantRequest.currency());
                        variant.setStock(variantRequest.stock());
                        variant.setAttributes(variantRequest.attributes());
                        product.addVariant(variant);
                    }
            );
        }
        Product savedProduct = productRepository.save(product);
        return productMapper.toResponse(savedProduct);
    }

    public ProductResponse getProductById(UUID id) {
        Product product = productRepository.findById(id).orElseThrow(
                () -> new ProductNotFoundException("Product Not Found: " + id)
        );
        return productMapper.toResponse(product);
    }

    @Transactional
    public ProductResponse updateVariantStock(UUID productId, UUID variantId, UpdateStockRequest request) {
        productRepository.findById(productId)
                .orElseThrow(() -> new ProductNotFoundException("Product Not Found: " + productId));

        ProductVariant variant = productVariantRepository.findByIdAndProductId(variantId, productId)
                .orElseThrow(() -> new ProductNotFoundException("Variant Not Found: " + variantId));

        variant.setStock(request.stock());
        productVariantRepository.save(variant);

        return productMapper.toResponse(variant.getProduct());
    }
}
