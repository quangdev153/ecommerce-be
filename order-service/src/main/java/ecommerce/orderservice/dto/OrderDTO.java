package ecommerce.orderservice.dto;

import ecommerce.authservice.entity.Address;
import ecommerce.orderservice.constraints.OrderStatus;
import ecommerce.orderservice.entity.OrderItem;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@Builder
@Data
@AllArgsConstructor
@NoArgsConstructor
public class OrderDTO {

    private Long addressId;
    private String fullShippingAddress;

    private Long id;
    private String paymentMethod;
    private List<OrderItemRequest> items;
    private List<OrderItem> orderItems;
    private OrderStatus status;
    private BigDecimal totalAmount;
    private String voucher;
    private Double shippingFee;


    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    @Builder
    public static class OrderItemRequest {
        private Long variantId;
        private Integer quantity;

        private String variantName;
        private String imageUrl;
        private BigDecimal priceAtPurchase;

    }


}
