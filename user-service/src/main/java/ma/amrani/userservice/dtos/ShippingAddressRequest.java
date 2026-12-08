package ma.amrani.userservice.dtos;

import ma.amrani.userservice.entities.UserProfile;

import java.util.UUID;

public record ShippingAddressRequest(
        String fullName,
        String street,
        String city,
        String postalCode,
        String country,
        String phone,
        boolean isDefault
) {}
