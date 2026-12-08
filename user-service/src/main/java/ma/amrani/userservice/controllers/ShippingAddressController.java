package ma.amrani.userservice.controllers;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import ma.amrani.userservice.dtos.ShippingAddressRequest;
import ma.amrani.userservice.dtos.ShippingAddressResponse;
import ma.amrani.userservice.services.ShippingAddressService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/shipping-address")
@RequiredArgsConstructor
public class ShippingAddressController {
    private final ShippingAddressService shippingAddressService;

    @PostMapping
    ShippingAddressResponse addShippingAddress(@AuthenticationPrincipal Jwt jwt ,@RequestBody @Valid ShippingAddressRequest request){
        return this.shippingAddressService.addShippingAddress(jwt.getSubject(), request);
    }

    @PutMapping("/{id}")
    ShippingAddressResponse updateShippingAddress(@AuthenticationPrincipal Jwt jwt, @RequestBody @Valid ShippingAddressRequest request, @PathVariable UUID id){
        return this.shippingAddressService.updateShippingAddress(jwt.getSubject(), request, id);
    }

    @DeleteMapping("/{id}")
    ResponseEntity<Void> removeShippingAddress(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID id){
        this.shippingAddressService.deleteShippingAddress(jwt.getSubject(), id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/default/{id}")
    ShippingAddressResponse makeShippingAddressDefault(@AuthenticationPrincipal Jwt jwt,@PathVariable UUID id){
        return this.shippingAddressService.makeShippingAddressDefault(jwt.getSubject(), id);
    }

    @GetMapping
    List<ShippingAddressResponse> getShippingAddresses(@AuthenticationPrincipal Jwt jwt){
        return this.shippingAddressService.getShippingAddresses(jwt.getSubject());
    }
}
