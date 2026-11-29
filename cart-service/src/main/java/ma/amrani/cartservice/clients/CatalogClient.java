package ma.amrani.cartservice.clients;

import ma.amrani.cartservice.dtos.CatalogProductResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.UUID;

@FeignClient(name="catalog-service")
public interface CatalogClient {
    @GetMapping("/products/{productId}")
    CatalogProductResponse getProductById(@PathVariable UUID productId);
}
