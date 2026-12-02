package ma.amrani.orderservice.dtos;

import ma.amrani.orderservice.entities.OrderStatus;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record OrderResponse(
        UUID id,
        String orderNumber,
        OrderStatus status,
        BigDecimal subtotal,
        BigDecimal discount,
        BigDecimal shippingCost,
        BigDecimal totalAmount,
        String currency,
        String couponCode,
        Instant createdAt,
        List<OrderItemResponse> items,
        ShippingAddressResponse shippingAddress
) {}
