package ecommerce.cartservice.dto;

import lombok.*;

@NoArgsConstructor
@AllArgsConstructor
@Builder
@Getter
@Setter
public class CartItemDTO {
    private Long variantId;
    private Integer quantity;

    private String variantName;
    private Boolean selected;
    private Double price;
    private Long stock;
    private String imageUrl;

}
