package ma.amrani.orderservice.dtos;

import jakarta.validation.constraints.NotBlank;

public record ShippingAddressRequest(
        @NotBlank String fullName,
        @NotBlank String street,
        @NotBlank String city,
        @NotBlank String postalCode,
        @NotBlank String country,
        String phone
) {}
