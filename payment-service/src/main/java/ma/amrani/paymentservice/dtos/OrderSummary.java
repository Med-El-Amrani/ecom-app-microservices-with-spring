package ma.amrani.paymentservice.dtos;

import java.math.BigDecimal;
import java.util.UUID;

public record OrderSummary(
        UUID id,
        String status,
        BigDecimal totalAmount,
        String currency
) {}
