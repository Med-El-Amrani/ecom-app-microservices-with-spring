package ma.amrani.catalogservice.services;

import com.fasterxml.jackson.core.JsonToken;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import ma.amrani.catalogservice.dtos.ProductRequest;
import ma.amrani.catalogservice.dtos.ProductResponse;
import ma.amrani.catalogservice.dtos.ProductUpdateRequest;
import ma.amrani.catalogservice.dtos.UpdateStockRequest;
import ma.amrani.catalogservice.entities.*;
import ma.amrani.catalogservice.mappers.ProductMapper;
import ma.amrani.catalogservice.repositories.*;
import org.hibernate.boot.model.naming.IllegalIdentifierException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.support.SimpleJpaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;
import java.util.UUID;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class ProductService {
    private final ProductRepository productRepository;
    private final ProductVariantRepository productVariantRepository;
    private final ProductImageRepository productImageRepository;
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

    public Page<ProductResponse> getProductsByBrandId(Long id, Pageable pageable){
        if(!brandRepository.existsById(id)) {
            throw new BrandNotFoundException("Brand Not Found " + id);
        }

        return productRepository.findByBrandId(id, pageable).map(productMapper::toResponse);
    }

    public Page<ProductResponse> getProductsByCategoryId(Long id, Pageable pageable){
        if(!categoryRepository.existsById(id)){
            throw new CategoryNotFoundException("Category Not Found " + id);
        }
        return productRepository.findByCategoryId(id, pageable).map(productMapper::toResponse);
    }

    public Page<ProductResponse> getProductsByCategoryIdAndBrandId(Long categoryId, Long brandId, Pageable pageable) {
        if(!brandRepository.existsById(brandId)){
            throw new BrandNotFoundException("Brand Not Found " + brandId);
        }
        if(!categoryRepository.existsById(categoryId)){
            throw new CategoryNotFoundException("Category Not Found " + categoryId);
        }
        return productRepository.findByCategoryIdAndBrandId(categoryId, brandId, pageable)
                .map(productMapper::toResponse);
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
    public void activateProduct(UUID id){
        Product product = productRepository.findById(id).orElseThrow(
                () -> new ProductNotFoundException("Product Not Found "+ id)
        );
        product.setActive(true);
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

    @Transactional
    public ProductResponse updateProduct(UUID id, ProductUpdateRequest request) {
        Product product = productRepository.findById(id).orElseThrow(
                () -> new ProductNotFoundException("Product Not Found " + id)
        );

        Category category = categoryRepository.findById(request.categoryId()).orElseThrow(
                () -> new CategoryNotFoundException("Category Not Found " + request.categoryId())
        );

        Brand brand = brandRepository.findById(request.brandId()).orElseThrow(
                () -> new BrandNotFoundException("Brand Not Found " + request.brandId())
        );

        product.setName(request.name());
        product.setDescription(request.description());
        product.setSlug(request.slug());
        product.setActive(request.active());
        product.setCategory(category);
        product.setBrand(brand);

        updateVariants(product, request.variants());
        updateImages(product, request.images());

        return productMapper.toResponse(productRepository.save(product));
    }

    private void updateVariants(Product product, List<ProductUpdateRequest.VariantRequest> requests){
        if(requests == null) return;

        // remove variants that are no longer present
        product.getVariants().removeIf(existing -> {
            return requests.stream().noneMatch(request -> Objects.equals(request.id(), existing.getId()));
        });

        for(ProductUpdateRequest.VariantRequest request : requests){
            ProductVariant productVariant;
            if(request.id() == null){
                productVariant = new ProductVariant();
                product.addVariant(productVariant);
            } else {
                productVariant = productVariantRepository.findById(request.id()).orElseThrow(
                        () -> new IllegalArgumentException("Variant does not exist " +
                                request.id())
                );
                if(!productVariant.getProduct().getId().equals(product.getId())){
                    throw new IllegalArgumentException("Variant doesn't belong to this product " + request.id());
                }
            }
            productVariant.setSku(request.sku());
            productVariant.setPrice(request.price());
            productVariant.setCurrency(request.currency());
            productVariant.setStock(request.stock());
            productVariant.setAttributes(request.attributes());
        }
    }

    private void updateImages(Product product, List<ProductUpdateRequest.ImageRequest> requests){
        if(requests == null) return;

        // remove images that are no longer present
        product.getImages().removeIf( existing ->
                requests.stream().noneMatch(
                request -> Objects.equals(request.id(), existing.getId())
                ));

        for(ProductUpdateRequest.ImageRequest request: requests){
            ProductImage image;
            if(request.id() == null){
                image = new ProductImage();
                product.addImage(image);
            } else {
                image = productImageRepository.findById(request.id()).orElseThrow(
                        () -> new IllegalArgumentException("Image does not exist " + request.id())
                );
                if(!image.getProduct().getId().equals(product.getId())){
                    throw new IllegalArgumentException("Image dosn't belong to this product " + request.id());
                }
            }
            image.setUrl(request.url());
            image.setPosition(request.position());
        }
    }
}
