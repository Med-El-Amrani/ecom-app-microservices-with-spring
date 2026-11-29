package ma.amrani.catalogservice.dtos;

import jakarta.validation.constraints.NotBlank;

public record BrandRequest(
        @NotBlank String name
) {
}
