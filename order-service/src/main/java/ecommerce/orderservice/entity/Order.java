package ecommerce.orderservice.entity;

import ecommerce.common.entity.BaseEntity;
import ecommerce.orderservice.constraints.OrderStatus;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.*;

import java.math.BigDecimal;

@Entity
@Table(name="orders")
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class Order extends BaseEntity {

        private Long userId;
        private Long shopId;

        private String orderName;
        private String orderPhone;
        private String orderFullAddress;

        private BigDecimal itemsPrice;
        private BigDecimal shippingFee;
        private BigDecimal discountAmount;
        private BigDecimal totalPrice;

        private String paymentMethod;
        private String paymentStatus;

        private OrderStatus orderStatus;
        private String trackingNumber; // mã vận đơn
        private String notes;
}
