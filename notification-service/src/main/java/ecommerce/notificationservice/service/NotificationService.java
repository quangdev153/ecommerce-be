package ecommerce.notificationservice.service;

import ecommerce.notificationservice.entity.Notification;
import ecommerce.notificationservice.repository.NotificationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class NotificationService {
    private final NotificationRepository notificationRepository;

    @Transactional
    public List<Notification> getHistory(Long userId){
        return notificationRepository.findByUserId(userId);
    }

    @Transactional
    public void readNotification(Long userId, Long id){
        Notification notification = notificationRepository.findByIdAndUserId(id,userId);
        notification.setIsRead(true);
        notificationRepository.save(notification);
    }

    @Transactional
    public void readAllNotification(Long userId){
        notificationRepository.readAllNotification(userId);
    }




}
