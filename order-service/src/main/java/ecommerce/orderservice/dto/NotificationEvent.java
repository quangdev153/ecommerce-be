package ecommerce.orderservice.dto;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Builder
@NoArgsConstructor
@AllArgsConstructor
@Data
public class NotificationEvent {
        private Long orderId;
        private Long userId;
        private String message;
        private String type;
}
