package ma.amrani.paymentservice.dtos;

import ma.amrani.paymentservice.entities.PaymentMethod;
import ma.amrani.paymentservice.entities.PaymentStatus;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record PaymentResponse(
        UUID id,
        UUID orderId,
        BigDecimal amount,
        String currency,
        PaymentMethod paymentMethod,
        PaymentStatus status,
        String idempotencyKey,
        String clientSecret,
        Instant createdAt
) {}
