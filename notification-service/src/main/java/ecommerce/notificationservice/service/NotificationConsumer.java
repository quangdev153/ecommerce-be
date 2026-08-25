package ecommerce.notificationservice.service;

import ecommerce.notificationservice.entity.Notification;
import ecommerce.notificationservice.repository.NotificationRepository;
import ecommerce.orderservice.dto.NotificationEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import tools.jackson.databind.ObjectMapper;

@Service
@Slf4j
@RequiredArgsConstructor
public class NotificationConsumer {
    private final SimpMessagingTemplate simpMessagingTemplate;
    private final NotificationRepository notificationRepository;


    @KafkaListener(topics = "order-notifications",groupId = "notification-group")
    public void handleNotificationEvent(NotificationEvent event){
        log.info("Nhận sự kiện từ order-service");
        Notification notification = Notification.builder()
                .type(event.getType())
                .title("Cập nhật đơn hàng")
                .userId(event.getUserId())
                .content(event.getMessage())
                .isRead(false)
                .build();
        notificationRepository.save(notification);
        log.info("Đã lưu thông báo vào db cho user {}",event.getUserId());

        simpMessagingTemplate.convertAndSendToUser(String.valueOf(event.getUserId()),"/queue/notification",event);

        log.info("Đã đẩy thông báo real-time qua Websocket");

    }
}
