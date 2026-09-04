package ecommerce.productservice.dto;

import ecommerce.productservice.constant.VoucherType;
import lombok.*;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class VoucherDTO {
    private String code;
    private VoucherType type;
    private Double discountValue;
    private Double minOrderAmount;
    private Integer usageLimit;
    private Boolean isActive;
}
