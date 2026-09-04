package ecommerce.productservice.entity;

import ecommerce.common.entity.BaseEntity;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.*;

import java.math.BigDecimal;

@Entity
@Table(name="product_variants")
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Getter
@Setter
public class ProductVariants extends BaseEntity {

    private String sku;

    private Long productId;

    private String variantName;

    private BigDecimal price;

    private String image;

    private Integer stock;



}
