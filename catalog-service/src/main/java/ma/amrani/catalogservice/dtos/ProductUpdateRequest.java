package ma.amrani.catalogservice.dtos;

import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public record ProductUpdateRequest(
        @NotBlank String name,
        String description,
        @NotBlank String slug,
        boolean active,
        @NotNull Long categoryId,
        @NotNull Long brandId,
        List<@Valid VariantRequest> variants,
        List<@Valid ImageRequest> images
) {
    public record VariantRequest(
            UUID id,
            @NotBlank String sku,
            @NotNull @DecimalMin("0.01") BigDecimal price,
            @NotBlank String currency,
            @NotNull @PositiveOrZero Integer stock,
            Map<String, String> attributes
    ) {}

    public record ImageRequest(
            UUID id,
            @NotBlank String url,
            @PositiveOrZero Integer position
    ) {}
}
