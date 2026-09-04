package ecommerce.chatservice.controller;

import ecommerce.chatservice.entity.Conversation;
import ecommerce.chatservice.entity.Message;
import ecommerce.chatservice.service.ChatService;
import ecommerce.common.dto.ApiResponse;
import ecommerce.common.dto.PageDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;


@RestController
@RequiredArgsConstructor
@RequestMapping("/api/chat")
public class ChatController {
    private final ChatService chatService;

    @GetMapping("/conversations")
    public ApiResponse<PageDTO<Conversation>> getConversation(@RequestHeader(name = "X-User-Id") long userId,
                                                              @RequestParam(defaultValue = "1") int page,
                                                              @RequestParam(defaultValue = "10") int size){
        return ApiResponse.success(chatService.getConversation(userId, page, size),"get-conversation-success");
    }

    @GetMapping("/messages/{partnerId}")
    public ApiResponse<PageDTO<Message>> getMessage(@RequestHeader(name = "X-User-Id") long userId,
                                             @PathVariable(name = "partnerId") long partnerId,
                                             @RequestParam(defaultValue = "1") int page,
                                             @RequestParam(defaultValue = "15") int size){
        return ApiResponse.success(chatService.getMessage(userId,partnerId,page,size),"get-message-success");
    }

    @PutMapping("/messages/{id}/read")
    public ApiResponse<Void> readMessage(@PathVariable(name = "id") String messageId){
        chatService.readMessage(messageId);
        return ApiResponse.success(null,"read-message-success");
    }

//    @PostMapping("/messages")
//    public ApiResponse<Void> giveMessageImage(List<String> urls){
//        chatService
//    }
}
