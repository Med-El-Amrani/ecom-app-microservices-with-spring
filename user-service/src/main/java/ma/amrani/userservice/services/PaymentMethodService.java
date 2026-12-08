package ma.amrani.userservice.services;

import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
import ma.amrani.userservice.dtos.PaymentMethodRequest;
import ma.amrani.userservice.dtos.PaymentMethodResponse;
import ma.amrani.userservice.entities.PaymentMethod;
import ma.amrani.userservice.entities.UserProfile;
import ma.amrani.userservice.repositories.PaymentMethodRepository;
import ma.amrani.userservice.repositories.UserProfileRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class PaymentMethodService {
    private final PaymentMethodRepository paymentMethodRepository;
    private final UserProfileRepository userProfileRepository;

    @Transactional
    public PaymentMethodResponse createPaymentMethod(@NotBlank String keycloakId, PaymentMethodRequest request) {
        UserProfile userProfile = this.userProfileRepository.findByKeycloakId(keycloakId).orElseThrow(
                () -> new UserNotFoundException("User Not Found")
        );
        PaymentMethod paymentMethod = new PaymentMethod();
        paymentMethod.setLabel(request.label());
        paymentMethod.setLast4(request.last4());
        paymentMethod.setType(request.type());
        paymentMethod.setExpiryMonth(request.expiryMonth());
        paymentMethod.setExpiryYear(request.expiryYear());
        paymentMethod.setUserProfile(userProfile);
        if(request.isDefault()){
            this.paymentMethodRepository.findByUserProfileId(paymentMethod.getUserProfile().getId())
                    .forEach(method -> {
                            method.setDefault(false);
                            this.paymentMethodRepository.save(method);
                        });
        }
        paymentMethod.setDefault(request.isDefault());
        return toResponse(paymentMethodRepository.save(paymentMethod));
    }

    @Transactional
    public void deletePaymentMethod(@NotBlank String keycloakId, UUID id) {


        PaymentMethod paymentMethod = this.paymentMethodRepository.findById(id).orElseThrow(
                () -> new IllegalArgumentException("Payment Method doesn't exist")
        );

        if(!paymentMethod.getUserProfile().getKeycloakId().equals(keycloakId)){
            throw new IllegalArgumentException("User access data that doesn't belong to him/her");
        }

        this.paymentMethodRepository.delete(paymentMethod);
    }

    public List<PaymentMethodResponse> getPaymentMethods(@NotBlank String keycloakId) {
        UserProfile userProfile = this.userProfileRepository.findByKeycloakId(keycloakId).orElseThrow(
                () -> new UserNotFoundException("User Not Found")
        );
        return this.paymentMethodRepository.findByUserProfileId(userProfile.getId())
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public PaymentMethodResponse makePaymentMethodDefault(@NotBlank String keycloakId, UUID id) {
        PaymentMethod paymentMethod = this.paymentMethodRepository.findById(id).orElseThrow(
                () -> new IllegalArgumentException("Payment Method doesn't exist")
        );

        if(!paymentMethod.getUserProfile().getKeycloakId().equals(keycloakId)){
            throw new IllegalArgumentException("User access data that doesn't belong to him/her");
        }

        this.paymentMethodRepository.findByUserProfileId(paymentMethod.getUserProfile().getId())
                        .forEach(method -> {
                            method.setDefault(false);
                            this.paymentMethodRepository.save(method);
                        });
        paymentMethod.setDefault(true);
        this.paymentMethodRepository.save(paymentMethod);
        return toResponse(paymentMethod);
    }

    public Optional<PaymentMethodResponse> getDefaultPaymentMethod(@NotBlank String keycloakId) {
        UserProfile userProfile = this.userProfileRepository.findByKeycloakId(keycloakId).orElseThrow(
                        () -> new UserNotFoundException("User Not Found")
                );
        return this.paymentMethodRepository
                .findByUserProfileIdAndIsDefaultTrue(userProfile.getId())
                .map(this::toResponse);
    }

    private PaymentMethodResponse toResponse(PaymentMethod paymentMethod){
        return new PaymentMethodResponse(
                paymentMethod.getId(),
                paymentMethod.getUserProfile().getId(),
                paymentMethod.getType(),
                paymentMethod.getLabel(),
                paymentMethod.getLast4(),
                paymentMethod.getExpiryMonth(),
                paymentMethod.getExpiryYear(),
                paymentMethod.isDefault()
        );
    }
}
