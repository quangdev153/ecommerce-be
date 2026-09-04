package ecommerce.productservice.dto;


import lombok.*;

@AllArgsConstructor
@NoArgsConstructor
@Builder
@Getter
@Setter
public class ProductImageDTO {
    private Long id;
    private Long productId;

    private String image;

    private Boolean isThumbnail;
}
