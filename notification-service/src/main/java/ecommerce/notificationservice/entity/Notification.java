package ecommerce.notificationservice.entity;

import ecommerce.common.entity.BaseEntity;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.*;

@Entity
@Table(name="notification")
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Builder
public class Notification extends BaseEntity {
    private Long userId;
    private String title;
    private String content;
    private String type; // order/system/promotion
    private Boolean isRead = false;
}
