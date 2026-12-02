package ma.amrani.paymentservice.dtos;

import jakarta.validation.constraints.NotNull;
import ma.amrani.paymentservice.entities.PaymentMethod;

import java.util.UUID;

public record PaymentRequest(
        @NotNull UUID orderId,
        @NotNull PaymentMethod paymentMethod,
        String idempotencyKey
) {}
