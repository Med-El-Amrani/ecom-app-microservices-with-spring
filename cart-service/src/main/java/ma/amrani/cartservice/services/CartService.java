package ma.amrani.cartservice.services;

import lombok.RequiredArgsConstructor;
import ma.amrani.cartservice.clients.CatalogClient;
import ma.amrani.cartservice.dtos.AddCartItemRequest;
import ma.amrani.cartservice.dtos.CartResponse;
import ma.amrani.cartservice.dtos.CatalogProductResponse;
import ma.amrani.cartservice.dtos.UpdateCartItemRequest;
import ma.amrani.cartservice.entities.Cart;
import ma.amrani.cartservice.entities.CartItem;
import ma.amrani.cartservice.mappers.CartMapper;
import ma.amrani.cartservice.repositories.CartRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class CartService {
    private final CartRepository cartRepository;
    private final CatalogClient catalogClient;
    private final CartMapper cartMapper;

    public CartResponse getCart(String customerId){
        Cart cart = cartRepository.findWithItemsByCustomerId(customerId)
                .orElseGet(() -> cartRepository.save(new Cart(customerId)));
        return cartMapper.toResponse(cart);
    }

    public CartResponse addItem(String customerId, AddCartItemRequest request){
        CatalogProductResponse product = catalogClient.getProductById(request.productId());
        CatalogProductResponse.VariantResponse variant = product.variants().stream()
                .filter( v -> v.id().equals(request.variantId()))
                .findFirst()
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Variant not found for this product"
                ));

        int currentQty = 0;
        Cart cart = getOrCreateCart(customerId);

        CartItem existingItem = cart.getItems().stream()
                .filter(item -> item.getVariantId().equals(variant.id()))
                .findFirst()
                .orElse(null);

        if (existingItem != null) {
            currentQty = existingItem.getQuantity();
        }
        if (variant.stock() < currentQty + request.quantity()) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Not enough stock. Available: " + (variant.stock() - currentQty)
            );
        }

        if(existingItem != null){
            existingItem.incrementQuantity(request.quantity());
        } else {
            CartItem newItem = new CartItem(
                    product.id(),
                    variant.id(),
                    product.name(),
                    variant.sku(),
                    variant.price(),
                    variant.currency(),
                    request.quantity()
            );
            cart.addItem(newItem);
        }
        return cartMapper.toResponse(cartRepository.save(cart));
    }

    public CartResponse updateItem(String customerId, UUID variantId, UpdateCartItemRequest request){
        Cart cart = getExistingCart(customerId);
        CartItem item = findItem(cart, variantId);
        item.updateQuantity(request.quantity());
        return cartMapper.toResponse(cartRepository.save(cart));
    }

    public CartResponse removeItem(
            String customerId,
            UUID variantId
    ) {
        Cart cart = getExistingCart(customerId);
        CartItem item = findItem(cart, variantId);
        cart.removeItem(item);
        return cartMapper.toResponse(cartRepository.save(cart));
    }

    public CartResponse clearCart(String customerId) {
        Cart cart = getExistingCart(customerId);
        cart.clearItems();
        return cartMapper.toResponse(cartRepository.save(cart));
    }

    private Cart getOrCreateCart(String customerId){
        return cartRepository.findWithItemsByCustomerId(customerId)
                .orElseGet(() -> cartRepository.save(new Cart(customerId)));
    }

    private Cart getExistingCart(String customerId){
        return cartRepository.findWithItemsByCustomerId(customerId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Cart not found"
                ));
    }

    private CartItem findItem(Cart cart, UUID variantId){
        return cart.getItems().stream()
                .filter(item -> item.getVariantId().equals(variantId))
                .findFirst()
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Cart item not found"
                ));
    }

}
