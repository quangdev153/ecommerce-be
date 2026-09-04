package ecommerce.orderservice.entity;


import ecommerce.common.entity.BaseEntity;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.*;

import java.math.BigDecimal;

@Entity
@Table(name = "order_items")
@Builder
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class OrderItem  extends BaseEntity {

    private Long orderId;
    private Long variantId;
    private Integer quantity;
    private String productName;
    private String variantName;
    private String variantImage;
    private BigDecimal unitPrice;

}
