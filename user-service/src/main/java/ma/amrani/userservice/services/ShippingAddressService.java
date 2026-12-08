package ma.amrani.userservice.services;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
import ma.amrani.userservice.dtos.ShippingAddressRequest;
import ma.amrani.userservice.dtos.ShippingAddressResponse;
import ma.amrani.userservice.entities.ShippingAddress;
import ma.amrani.userservice.entities.UserProfile;
import ma.amrani.userservice.repositories.ShippingAddressRepository;
import ma.amrani.userservice.repositories.UserProfileRepository;
import org.jspecify.annotations.Nullable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;
import java.util.UUID;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class ShippingAddressService {
    private final ShippingAddressRepository shippingAddressRepository;
    private final UserProfileRepository userProfileRepository;
    @Transactional
    public ShippingAddressResponse addShippingAddress(@NotBlank String keycloakId, @Valid ShippingAddressRequest request) {
        UserProfile userProfile = this.userProfileRepository.findByKeycloakId(keycloakId).orElseThrow(
                () -> new UserNotFoundException("User Not Found")
        );
        ShippingAddress shippingAddress = new ShippingAddress();
        shippingAddress.setFullName(request.fullName());
        shippingAddress.setStreet(request.street());
        shippingAddress.setCity(request.city());
        shippingAddress.setPostalCode(request.postalCode());
        shippingAddress.setCountry(request.country());
        shippingAddress.setPhone(request.phone());
        shippingAddress.setUserProfile(userProfile);
        if(!shippingAddress.isDefault() && request.isDefault()){
            this.shippingAddressRepository.findByUserProfileId(shippingAddress.getUserProfile().getId())
                    .forEach(address -> {
                        address.setDefault(false);
                        this.shippingAddressRepository.save(address);
                    });
        }
        shippingAddress.setDefault(request.isDefault());
        return toResponse(shippingAddressRepository.save(shippingAddress));
    }

    @Transactional
    public ShippingAddressResponse updateShippingAddress(@NotBlank String keycloakId, @Valid ShippingAddressRequest request, UUID id) {
        ShippingAddress shippingAddress = this.shippingAddressRepository.findById(id).orElseThrow(
                () -> new IllegalArgumentException("Shipping Address not Found")
        );
        if(!Objects.equals(shippingAddress.getUserProfile().getKeycloakId(), keycloakId)){
            throw new UserNotFoundException("User Not Found");
        }
        shippingAddress.setFullName(request.fullName());
        shippingAddress.setStreet(request.street());
        shippingAddress.setCity(request.city());
        shippingAddress.setPostalCode(request.postalCode());
        shippingAddress.setCountry(request.country());
        shippingAddress.setPhone(request.phone());
        if(!shippingAddress.isDefault() && request.isDefault()){
            this.shippingAddressRepository.findByUserProfileId(shippingAddress.getUserProfile().getId())
                    .forEach(address -> {
                        address.setDefault(false);
                        this.shippingAddressRepository.save(address);
                    });
        }
        shippingAddress.setDefault(request.isDefault());
        return toResponse(shippingAddressRepository.save(shippingAddress));
    }

    @Transactional
    public void deleteShippingAddress(@NotBlank String keycloakId, UUID id) {
        ShippingAddress shippingAddress = this.shippingAddressRepository.findById(id).orElseThrow(
                () -> new IllegalArgumentException("Shipping Address Not Found")
        );
        if(!Objects.equals(shippingAddress.getUserProfile().getKeycloakId(), keycloakId)){
            throw new UserNotFoundException("User Not Found Exception");
        }

        this.shippingAddressRepository.delete(shippingAddress);
    }

    @Transactional
    public ShippingAddressResponse makeShippingAddressDefault(@NotBlank String keycloakId, UUID id) {
        ShippingAddress shippingAddress = this.shippingAddressRepository.findById(id).orElseThrow(
                () -> new IllegalArgumentException("Shipping Address Not Found")
        );
        if(!Objects.equals(shippingAddress.getUserProfile().getKeycloakId(), keycloakId)){
            throw new UserNotFoundException("User Not Found Exception");
        }
        this.shippingAddressRepository.findByUserProfileId(shippingAddress.getUserProfile().getId())
                .forEach(address -> {
                    address.setDefault(false);
                    this.shippingAddressRepository.save(address);
                });
        shippingAddress.setDefault(true);
        this.shippingAddressRepository.save(shippingAddress);
        return toResponse(shippingAddress);
    }

    public List<ShippingAddressResponse> getShippingAddresses(@NotBlank String keycloakId) {
        UserProfile userProfile = this.userProfileRepository.findByKeycloakId(keycloakId)
                .orElseThrow(() -> new UserNotFoundException("User not found"));
        return this.shippingAddressRepository.findByUserProfileId(userProfile.getId())
                .stream()
                .map(this::toResponse)
                .toList();
    }


    private ShippingAddressResponse toResponse(ShippingAddress shippingAddress){
        return new ShippingAddressResponse(
                shippingAddress.getId(),
                shippingAddress.getUserProfile().getId(),
                shippingAddress.getFullName(),
                shippingAddress.getStreet(),
                shippingAddress.getCity(),
                shippingAddress.getPostalCode(),
                shippingAddress.getCountry(),
                shippingAddress.getPhone(),
                shippingAddress.isDefault()
        );
    }
}
