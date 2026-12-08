package ma.amrani.userservice.dtos;

import jakarta.persistence.*;
import ma.amrani.userservice.entities.PaymentType;
import ma.amrani.userservice.entities.UserProfile;

import java.util.UUID;

public record PaymentMethodResponse(
        UUID id,
        UUID userProfileId,
        PaymentType type,      // CARD, PAYPAL, etc.
        String label,    // ex: "Visa **** 4242"
        String last4,           // pour les cartes
        String expiryMonth,
        String expiryYear,
        boolean isDefault
) {
}
