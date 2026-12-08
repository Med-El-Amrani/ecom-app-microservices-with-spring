package ma.amrani.userservice.services;

import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
import ma.amrani.userservice.dtos.UserProfileRequest;
import ma.amrani.userservice.dtos.UserProfileResponse;
import ma.amrani.userservice.entities.UserProfile;
import ma.amrani.userservice.repositories.UserProfileRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class UserProfileService {
    private final UserProfileRepository userProfileRepository;

    public UserProfileResponse getProfile(UUID id){
        UserProfile user = this.userProfileRepository.findById(id).orElseThrow(
                () -> new UserNotFoundException("User Not Found of id: " + id)
        );
        return toResponse(user);
    }

    public Page<UserProfileResponse> geUsers(Pageable pageable){
        return this.userProfileRepository.findAll(pageable).map(this::toResponse);
    }

    @Transactional
    public UserProfileResponse getOrCreateMyProfile(String keycloakId,
                                                    String email,
                                                    String firstname,
                                                    String lastName) {
        UserProfile user = this.userProfileRepository.findByKeycloakId(keycloakId).orElseGet(
                () -> {
                    UserProfile userProfile = new UserProfile();
                    userProfile.setKeycloakId(keycloakId);
                    userProfile.setEmail(email);
                    userProfile.setFirstname(firstname);
                    userProfile.setLastname(lastName);
                    return this.userProfileRepository.save(userProfile);
                }
        );
        return toResponse(user);
    }


    @Transactional
    public UserProfileResponse updateProfile(@NotBlank String keycloakId, UserProfileRequest request){
        UserProfile userProfile = this.userProfileRepository.findByKeycloakId(keycloakId).orElseThrow(
                () -> new UserNotFoundException("User Not Found, keycloak id: " + keycloakId)
        );
        userProfile.setEmail(request.email());
        userProfile.setFirstname(request.firstname());
        userProfile.setLastname(request.lastname());
        userProfile.setPhone(request.phone());
        return toResponse(this.userProfileRepository.save(userProfile));
    }

    private UserProfileResponse toResponse(UserProfile userProfile){
        return new UserProfileResponse(
                userProfile.getId(),
                userProfile.getEmail(),
                userProfile.getFirstname(),
                userProfile.getLastname(),
                userProfile.getPhone()
                );
    }


}
