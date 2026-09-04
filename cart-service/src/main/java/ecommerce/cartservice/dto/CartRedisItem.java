package ecommerce.cartservice.dto;

import lombok.*;

@NoArgsConstructor
@AllArgsConstructor
@Builder
@Getter
@Setter
public class CartRedisItem {
    private Integer quantity;
    private Boolean selected;
}
