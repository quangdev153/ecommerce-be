package ecommerce.chatservice.controller;

import ecommerce.chatservice.service.ChatService;
import ecommerce.common.dto.ApiResponse;
import lombok.*;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Controller;

import java.util.List;

@Controller
@RequiredArgsConstructor
public class WebSocketChatController {
    private final ChatService chatService;

    @MessageMapping("/chat/send")
    public ApiResponse<Void> receivedMessage(@Payload ChatPayload chatPayload,
                                             @Header(name = "X-User-Id") String senderId) {
        Long senderIdLong = Long.parseLong(senderId);
        chatService.receivedMessage(senderIdLong,chatPayload.getReceiveId(),chatPayload.getMessage(),chatPayload.getType());
        return ApiResponse.success(null,"received-message-success");
    }

    @MessageMapping("/chat/send/image")
    public ApiResponse<Void> receivedMessage(@Payload ChatPayloadList chatPayload,
                                             @Header(name = "X-User-Id") String senderId) {
        Long senderIdLong = Long.parseLong(senderId);
        chatService.receivedMessageImage(senderIdLong,chatPayload.getReceiveId(),chatPayload.getMessages(),chatPayload.getType());
        return ApiResponse.success(null,"received-message-image-success");
    }


    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ChatPayload{
        private Long receiveId;
        private String message;
        private String type;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ChatPayloadList{
        private Long receiveId;
        private List<String> messages;
        private String type;
    }

}
