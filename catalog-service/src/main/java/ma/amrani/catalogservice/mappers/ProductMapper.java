package ma.amrani.catalogservice.mappers;

import ma.amrani.catalogservice.dtos.ProductResponse;
import ma.amrani.catalogservice.entities.Product;
import org.springframework.stereotype.Component;

@Component
public class ProductMapper {
    public ProductResponse toResponse(Product product){
        var variants = product.getVariants()
                .stream()
                .map(v -> new ProductResponse.VariantResponse(
                        v.getId(),
                        v.getSku(),
                        v.getPrice(),
                        v.getCurrency(),
                        v.getStock(),
                        v.getAttributes()
                ))
                .toList();
        var images = product.getImages()
                .stream()
                .map(v -> new ProductResponse.ImageResponse(
                        v.getId(),
                        v.getUrl(),
                        v.getPosition() != null ? v.getPosition() : 0
                )).toList();

        return new ProductResponse(
                product.getId(),
                product.getName(),
                product.getDescription(),
                product.getSlug(),
                product.getCategory().getName(),
                product.getBrand().getName(),
                variants,
                images
        );
    }
}
