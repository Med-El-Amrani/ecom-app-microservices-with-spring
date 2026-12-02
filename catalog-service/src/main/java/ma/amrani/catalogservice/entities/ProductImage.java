package ma.amrani.catalogservice.entities;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.UUID;

@Entity
@Table(name = "product_images")
@Getter @Setter
@NoArgsConstructor
public class ProductImage {
    @Id
    private UUID id;

    @Column(nullable = false)
    private String url;

    @Column(nullable = false, columnDefinition = "int default 0")
    private Integer position = 0;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name ="product_id", nullable = false)
    private Product product;

    @PrePersist
    public void prePersit(){
        if(id == null){
            id = UUID.randomUUID();
        }
    }
}
