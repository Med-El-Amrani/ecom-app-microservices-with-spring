package ma.amrani.orderservice.dtos;

public record ShippingAddressResponse(
        String fullName,
        String street,
        String city,
        String postalCode,
        String country,
        String phone
) {}
