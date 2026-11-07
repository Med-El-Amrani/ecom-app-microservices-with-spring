package ma.amrani.catalogservice.controllers;

import lombok.RequiredArgsConstructor;
import ma.amrani.catalogservice.dtos.ProductResponse;
import ma.amrani.catalogservice.services.ProductService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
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

    // GET /products/iphone-15
    @GetMapping("/{slug}")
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

}
