package ma.amrani.userservice.dtos;

import ma.amrani.userservice.entities.PaymentType;

import java.util.UUID;

public record PaymentMethodRequest(
        PaymentType type,      // CARD, PAYPAL, etc.
        String label,    // ex: "Visa **** 4242"
        String last4,           // pour les cartes
        String expiryMonth,
        String expiryYear,
        boolean isDefault
) {
}
