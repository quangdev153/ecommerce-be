package ecommerce.orderservice.entity;


import ecommerce.common.entity.BaseEntity;
import ecommerce.orderservice.constraints.PaymentStatus;
import jakarta.persistence.Entity;
import lombok.*;

@Entity
@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class PaymentTransaction extends BaseEntity {
    private Long orderId;
    private String provider;
    private String transactionId;
    private PaymentStatus status;
}
