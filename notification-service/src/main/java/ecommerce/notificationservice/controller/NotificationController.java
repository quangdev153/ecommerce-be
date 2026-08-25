package ecommerce.notificationservice.controller;

import ecommerce.common.dto.ApiResponse;
import ecommerce.notificationservice.entity.Notification;
import ecommerce.notificationservice.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/notification")
@RequiredArgsConstructor
public class NotificationController {
    private final NotificationService notificationService;

    @GetMapping("/history")
    public ApiResponse<List<Notification>> getHistory(@RequestHeader(name = "X-User-Id") Long userId){
        return ApiResponse.success(notificationService.getHistory(userId),"get-history-notification-success");
    }

    @PutMapping("/{id}/read")
    public ApiResponse<Void> readNotification(@RequestHeader(name = "X-User-Id") Long userId,@PathVariable Long id){
        notificationService.readNotification(userId,id);
        return ApiResponse.success(null,"read-notification-success");
    }

    @PutMapping("/read-all")
    public ApiResponse<Void> readAllNotification(@RequestHeader(name = "X-User-Id") Long userId){
        notificationService.readAllNotification(userId);
        return ApiResponse.success(null,"read-all-notification-success");
    }




}
