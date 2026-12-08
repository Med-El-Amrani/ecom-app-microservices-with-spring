package ma.amrani.userservice.dtos;

import jakarta.validation.constraints.NotBlank;

public record UserProfileRequest(
        String email,
        @NotBlank String firstname,
        @NotBlank String lastname,
        @NotBlank String phone
) {
}
