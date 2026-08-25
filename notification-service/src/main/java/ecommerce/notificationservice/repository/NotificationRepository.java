package ecommerce.notificationservice.repository;

import ecommerce.common.repository.BaseRepository;
import ecommerce.notificationservice.entity.Notification;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface NotificationRepository extends BaseRepository<Notification,Long> {
    List<Notification> findByUserId(Long userId);

    Notification findByIdAndUserId(Long id,Long userId);

    @Modifying
    @Query("""
        Update Notification n set n.isRead = true where n.userId= :userId
""")
    void readAllNotification(@Param("userId") Long userId);
}
