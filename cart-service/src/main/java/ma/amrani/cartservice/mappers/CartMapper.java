package ma.amrani.cartservice.mappers;

import ma.amrani.cartservice.dtos.CartItemResponse;
import ma.amrani.cartservice.dtos.CartResponse;
import ma.amrani.cartservice.entities.Cart;
import ma.amrani.cartservice.entities.CartItem;
import org.springframework.stereotype.Component;

@Component
public class CartMapper {
    public CartResponse toResponse(Cart cart){
        var items = cart.getItems().stream()
                .map(item -> new CartItemResponse(
                        item.getId(),
                        item.getProductId(),
                        item.getVariantId(),
                        item.getProductName(),
                        item.getSku(),
                        item.getUnitPrice(),
                        item.getCurrency(),
                        item.getQuantity(),
                        item.getSubtotal()
                ))
                .toList();

        int totalItems = cart.getItems().stream()
                .mapToInt(CartItem::getQuantity)
                .sum();

        return new CartResponse(
                cart.getId(),
                items,
                totalItems,
                cart.getCreatedAt(),
                cart.getUpdatedAt()
        );
    }
}
