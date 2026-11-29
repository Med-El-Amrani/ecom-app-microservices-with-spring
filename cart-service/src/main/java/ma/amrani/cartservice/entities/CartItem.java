package ma.amrani.cartservice.entities;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.UUID;

@Entity
@Table(
        name = "cart_items",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_cart_variant",
                        columnNames = {"cart_id", "variant_id"}
                )
        }
)
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class CartItem {
    @Id
    private UUID id;

    @Setter
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cart_id", nullable = false)
    private Cart cart;

    @Column(nullable = false)
    private UUID productId;

    @Column(nullable = false)
    private UUID variantId;

    @Column(nullable = false)
    private String productName;

    @Column(nullable = false)
    private String sku;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal unitPrice;

    @Column(nullable = false, length = 3)
    private String currency;

    @Column(nullable = false)
    private Integer quantity;

    public CartItem(
            UUID productId,
            UUID variantId,
            String productName,
            String sku,
            BigDecimal unitPrice,
            String currency,
            Integer quantity
    ) {
        this.productId = productId;
        this.variantId = variantId;
        this.productName = productName;
        this.sku = sku;
        this.unitPrice = unitPrice;
        this.currency = currency;
        this.quantity = quantity;
    }

    public void updateQuantity(Integer quantity){
        this.quantity = quantity;
    }

    public void incrementQuantity(Integer amount){
        this.quantity += amount;
    }

    public BigDecimal getSubtotal(){
        return unitPrice.multiply(BigDecimal.valueOf(quantity));
    }

    @PrePersist
    public void prePersist(){
        if(id == null){
            id = UUID.randomUUID();
        }
    }
}
