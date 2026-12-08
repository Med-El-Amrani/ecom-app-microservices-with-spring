package ma.amrani.userservice.controllers;

import lombok.RequiredArgsConstructor;
import ma.amrani.userservice.dtos.PaymentMethodRequest;
import ma.amrani.userservice.dtos.PaymentMethodResponse;
import ma.amrani.userservice.services.PaymentMethodService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/pay-methods")
@RequiredArgsConstructor
public class PaymentMethodController {
    private final PaymentMethodService paymentMethodService;

    @PostMapping
    public PaymentMethodResponse addPaymentMethod(@AuthenticationPrincipal Jwt jwt, @RequestBody @Valid PaymentMethodRequest request){
        return this.paymentMethodService.createPaymentMethod(jwt.getSubject(), request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> removePaymentMethod(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID id){
        this.paymentMethodService.deletePaymentMethod(jwt.getSubject(), id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/default/{id}")
    public PaymentMethodResponse makePaymentMethodDefault(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID id){
        return this.paymentMethodService.makePaymentMethodDefault(jwt.getSubject(), id);
    }

    @GetMapping
    public List<PaymentMethodResponse> getPaymentMethods(@AuthenticationPrincipal Jwt jwt){
        return this.paymentMethodService.getPaymentMethods(jwt.getSubject());
    }

    @GetMapping("/default")
    public ResponseEntity<PaymentMethodResponse> getDefaultPaymentMethod(@AuthenticationPrincipal Jwt jwt){
        return this.paymentMethodService.getDefaultPaymentMethod(jwt.getSubject())
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.noContent().build());
    }

}
