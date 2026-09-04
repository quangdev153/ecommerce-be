package ecommerce.productservice.entity;

import ecommerce.common.entity.BaseEntity;
import ecommerce.productservice.constant.VoucherType;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.*;

import java.math.BigDecimal;

@Entity
@Table(name="vouchers")
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Builder
public class Voucher extends BaseEntity {
    private String code;
    private Long shopId;
    private VoucherType type; // Trừ thẳng/giảm giá%
    private Double discountValue;
    private Double minOrderAmount;
    private Integer usageLimit;
    private Boolean isActive;
}
