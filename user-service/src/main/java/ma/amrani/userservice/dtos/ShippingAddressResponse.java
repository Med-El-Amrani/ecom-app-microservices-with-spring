package ma.amrani.userservice.dtos;

import jakarta.persistence.*;
import ma.amrani.userservice.entities.UserProfile;

import java.util.UUID;

public record ShippingAddressResponse(
        UUID id,
        UUID userProfileId,
        String fullName,
        String street,
        String city,
        String postalCode,
        String country,
        String phone,
        boolean isDefault
) {}
