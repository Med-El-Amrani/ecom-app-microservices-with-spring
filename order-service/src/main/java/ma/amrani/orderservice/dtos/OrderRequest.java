package ma.amrani.orderservice.dtos;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

public record OrderRequest(
        @NotNull @Valid ShippingAddressRequest shippingAddress,
        String couponCode
) {}
