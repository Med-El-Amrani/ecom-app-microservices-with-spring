package ma.amrani.orderservice.dtos;

import ma.amrani.orderservice.entities.OrderStatus;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record OrderSummaryResponse(
        UUID id,
        String orderNumber,
        OrderStatus status,
        BigDecimal totalAmount,
        String currency,
        Instant createdAt
) {}
