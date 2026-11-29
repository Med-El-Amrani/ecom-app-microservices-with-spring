package ma.amrani.cartservice.dtos;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.util.UUID;

public record AddCartItemRequest(
        @NotNull UUID productId,
        @NotNull UUID variantId,
        @NotNull @Positive Integer quantity
) {
}

