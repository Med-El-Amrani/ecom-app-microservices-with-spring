package ma.amrani.catalogservice.dtos;


import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public record ProductRequest(
    @NotBlank String name,
    String description,
    @NotBlank String slug,
    @NotNull boolean active,
    @NotNull Long categoryId,
    @NotNull Long brandId,
    List<@Valid VariantRequest> variants,
    List<@Valid ImageRequest> images
) {
    public record VariantRequest(
        @NotBlank String sku,
        @NotNull @DecimalMin("0.01") BigDecimal price,
        @NotBlank String currency,
        @NotNull @PositiveOrZero int stock,
        Map<String, String> attributes
    ) {}

    public record ImageRequest(
        @NotBlank String url,
        @PositiveOrZero int position
    ){}
}
