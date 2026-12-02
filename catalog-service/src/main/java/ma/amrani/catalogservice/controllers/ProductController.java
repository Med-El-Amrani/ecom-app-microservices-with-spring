package ma.amrani.catalogservice.controllers;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import ma.amrani.catalogservice.dtos.ProductRequest;
import ma.amrani.catalogservice.dtos.ProductResponse;
import ma.amrani.catalogservice.dtos.UpdateStockRequest;
import ma.amrani.catalogservice.services.ProductService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/products")
@RequiredArgsConstructor
public class ProductController {
    private final ProductService productService;

    // GET /products?page=0&size=12
    @GetMapping
    public Page<ProductResponse> getProducts(
            @RequestParam(required = false) String search,
            @PageableDefault(size = 12, sort = "createdAt") Pageable pageable
            ){
        return productService.getProducts(search, pageable);
    }

    @GetMapping("/{id}")
    public ProductResponse getProductById(@PathVariable UUID id){
        return productService.getProductById(id);
    }

    // GET /products/slug/iphone-15
    @GetMapping("/slug/{slug}")
    public ProductResponse getProductBySlug(
            @PathVariable String slug
    ){
        return productService.getProductBySlug(slug);
    }

    // DELETE /products/{id}
    @DeleteMapping("/{id}")
    public void deactivateProduct(@PathVariable UUID id){
        productService.deactivateProduct(id);
    }

    @PostMapping
    public ResponseEntity<ProductResponse> createProduct(@Valid @RequestBody ProductRequest request){
        ProductResponse product =  productService.addProduct(request);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(product);
    }

    // PATCH /products/{productId}/variants/{variantId}/stock
    @PatchMapping("/{productId}/variants/{variantId}/stock")
    public ProductResponse updateVariantStock(
            @PathVariable UUID productId,
            @PathVariable UUID variantId,
            @Valid @RequestBody UpdateStockRequest request) {
        return productService.updateVariantStock(productId, variantId, request);
    }
}
