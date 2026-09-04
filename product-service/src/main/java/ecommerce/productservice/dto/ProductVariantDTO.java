package ecommerce.productservice.dto;

import lombok.*;

import java.math.BigDecimal;


@Builder
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class ProductVariantDTO {
    private Long id;

    private String sku;

    private Long productId;

    private String variantName;

    private BigDecimal price;

    private String image;

    private Integer stock;
}
