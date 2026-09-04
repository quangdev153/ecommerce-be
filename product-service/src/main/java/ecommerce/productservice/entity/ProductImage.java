package ecommerce.productservice.entity;


import ecommerce.common.entity.BaseEntity;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.*;

@Entity
@Table(name="product_image")
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Builder
public class ProductImage extends BaseEntity {
    private Long productId;

    private String image;

    private Boolean isThumbnail;
}
