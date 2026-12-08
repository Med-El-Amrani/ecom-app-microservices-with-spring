package ma.amrani.userservice.entities;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.UUID;

@Entity
@Table(name="payment_methods")
@Getter @Setter
@NoArgsConstructor
public class PaymentMethod {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_profile_id", nullable = false)
    private UserProfile userProfile;

    @Enumerated(EnumType.STRING)
    private PaymentType type;       // CARD, PAYPAL, etc.

    private String label;           // ex: "Visa **** 4242"
    private String last4;           // pour les cartes
    private String expiryMonth;
    private String expiryYear;

    private boolean isDefault;
}
