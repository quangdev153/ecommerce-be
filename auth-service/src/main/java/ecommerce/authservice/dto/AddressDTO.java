package ecommerce.authservice.dto;

import lombok.*;

@Builder
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class AddressDTO {
    private String addressName;
    private Boolean isDefault;
    private String ward;
    private String city;
    private String ownerName;
    private String type;
}
