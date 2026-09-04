package ecommerce.productservice.dto;


import lombok.*;

@Builder
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class ShopDTO {
    private String name;
    private String address;
    private String description;
    private Long rating;
    private Boolean isDeleted;
    private Long ownerId;
    private String logo;
}
