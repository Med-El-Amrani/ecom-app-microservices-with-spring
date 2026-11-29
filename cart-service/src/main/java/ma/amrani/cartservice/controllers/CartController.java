package ma.amrani.cartservice.controllers;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import ma.amrani.cartservice.dtos.AddCartItemRequest;
import ma.amrani.cartservice.dtos.CartResponse;
import ma.amrani.cartservice.dtos.UpdateCartItemRequest;
import ma.amrani.cartservice.services.CartService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/cart")
@RequiredArgsConstructor
public class CartController {
    private final CartService cartService;

    @GetMapping
    public CartResponse getCart(@AuthenticationPrincipal Jwt jwt){
        return cartService.getCart(jwt.getSubject());
    }

    @PostMapping("/items")
    public CartResponse addItem(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody AddCartItemRequest request){
        return cartService.addItem(jwt.getSubject(), request);
    }

    @PutMapping("/items/{variantId}")
    public CartResponse updateItem(@AuthenticationPrincipal Jwt jwt,
                                   @PathVariable UUID variantId,
                                   @Valid @RequestBody UpdateCartItemRequest request){
        return cartService.updateItem(jwt.getSubject(), variantId, request);
    }

    @DeleteMapping("/items/{variantId}")
    public CartResponse removeItem(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID variantId){
        return cartService.removeItem(jwt.getSubject(), variantId);
    }

    @DeleteMapping
    public CartResponse clearCart(@AuthenticationPrincipal Jwt jwt){
        return cartService.clearCart(jwt.getSubject());
    }
}
