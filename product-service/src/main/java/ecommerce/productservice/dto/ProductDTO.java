package ecommerce.productservice.dto;


import ecommerce.productservice.entity.ProductVariants;
import lombok.*;

import java.math.BigDecimal;
import java.util.List;

@Builder
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class ProductDTO {
    private String name;

    private String description;


    private  Boolean isDeleted;

    private Boolean active;

    private String slug;

    private Long id;
    private Long shopId;

    private Long categoryIds;
//    private List<CategoryDTO> categories;
    private List<ProductVariantDTO> variants;
    private List<ProductImageDTO> images;

}
