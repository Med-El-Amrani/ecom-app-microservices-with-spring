package ma.amrani.cartservice.dtos;

import java.math.BigDecimal;
import java.util.UUID;

public record CartItemResponse(
        UUID id,
        UUID productId,
        UUID variantId,
        String productName,
        String sku,
        BigDecimal unitPrice,
        String currency,
        Integer quantity,
        BigDecimal subtotal
) {
}
