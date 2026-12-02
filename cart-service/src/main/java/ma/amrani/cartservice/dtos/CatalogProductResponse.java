package ma.amrani.cartservice.dtos;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public record CatalogProductResponse(
        UUID id,
        String name,
        String description,
        String slug,
        String category,
        String brand,
        List<VariantResponse> variants,
        List<ImageResponse> images
) {
    public record VariantResponse(
            UUID id,
            String sku,
            BigDecimal price,
            String currency,
            Integer stock,
            Map<String, String> attributes
    ) {}

    public record ImageResponse(
            UUID id,
            String url,
            int position
    ) {}
}