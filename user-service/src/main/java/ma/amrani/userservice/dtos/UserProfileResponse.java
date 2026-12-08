package ma.amrani.userservice.dtos;


import jakarta.validation.constraints.NotBlank;
import ma.amrani.userservice.entities.PaymentMethod;

import java.util.List;
import java.util.UUID;

public record UserProfileResponse(
        UUID id,
        String email,
        String firstname,
        String lastname,
        String phone
) {
}
