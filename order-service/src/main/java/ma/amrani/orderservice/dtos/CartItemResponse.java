package ma.amrani.orderservice.dtos;

import java.math.BigDecimal;
import java.util.UUID;

public record CartItemResponse(
        UUID productId,
        UUID variantId,
        String productName,
        String sku,
        BigDecimal unitPrice,
        String currency,
        int quantity
) {}
