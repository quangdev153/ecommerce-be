package ecommerce.chatservice.service;

import ecommerce.chatservice.entity.Conversation;
import ecommerce.chatservice.entity.Message;
import ecommerce.chatservice.repository.ConversationRepository;
import ecommerce.chatservice.repository.MessageRepository;
import ecommerce.common.dto.PageDTO;
import ecommerce.common.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class ChatService {
    private final ConversationRepository conversationRepository;
    private final MessageRepository messageRepository;
    private final SimpMessagingTemplate simpMessagingTemplate;

    @Transactional
    public PageDTO<Conversation> getConversation(Long userId, int page, int size) {
        Pageable pageable = PageRequest.of(page-1,size);
        Page<Conversation> conversationsPage = conversationRepository.findByParticipantsContainingOrderByUpdatedAtDesc(userId,pageable);
        PageDTO<Conversation> conversationPageDTO = new PageDTO<>();
        conversationPageDTO.setPage(conversationsPage.getNumber());
        conversationPageDTO.setHasMore(conversationsPage.hasNext());
        conversationPageDTO.setData(conversationsPage.getContent());
        conversationPageDTO.setTotal(conversationsPage.getTotalPages());
        return conversationPageDTO;
    }

    @Transactional
    public PageDTO<Message> getMessage(Long userId, Long partnerId, int page, int size){
        Pageable pageable = PageRequest.of(page-1,size);
    Conversation conversation = conversationRepository.findByParticipantsContainingAndParticipantsContaining(userId,partnerId).orElseThrow(() -> new ResourceNotFoundException("Chưa có cuộc trò chuyện nào giữa 2 người"));
    Page<Message> messagePage = messageRepository.findByConversationId(conversation.getId(),pageable);
    PageDTO<Message> messagePageDTO = new PageDTO<>();
    messagePageDTO.setPage(messagePage.getNumber());
    messagePageDTO.setHasMore(messagePage.hasNext());
    messagePageDTO.setData(messagePage.getContent());
    messagePageDTO.setTotal(messagePage.getTotalPages());
    return messagePageDTO;
    }

    @Transactional
    public void readMessage(String messageId){
        Message message = messageRepository.findById(messageId)
                .orElseThrow(()-> new ResourceNotFoundException("Không tin thấy tin nhắn có id: {}",messageId));
        message.setIsRead(true);
        messageRepository.save(message);
    }


    @Transactional
    public void receivedMessage(Long senderId, Long receiverId,String message, String type){
            Optional<Conversation> exitsConver = conversationRepository.findByParticipantsContainingAndParticipantsContaining(senderId,receiverId);
            Conversation conversation;
            if(exitsConver.isPresent()){
                conversation = exitsConver.get();
            }
            else{
                conversation= Conversation.builder()
                        .participants(List.of(senderId,receiverId))
                        .build();
                conversationRepository.save(conversation);
                log.info("Tạo cuộc hội thoại mới thành công");
            }

            conversation.setLastMessage(message);
            conversation.setUpdatedAt(new Date());
            conversationRepository.save(conversation);

            Message message1 = Message.builder()
                    .isRead(false)
                    .senderId(senderId)
                    .conversationId(conversation.getId())
                    .type(type)
                    .createdAt(new Date())
                    .content(message)
                    .build();
            messageRepository.save(message1);
            log.info("Lưu thành công tin nhắn vào db");

            simpMessagingTemplate.convertAndSendToUser(String.valueOf(receiverId),"/queue/messages",message1);

    }

    @Transactional
    public void receivedMessageImage(Long senderId, Long receiverId, List<String> messages, String type){
        Optional<Conversation> exitsConver = conversationRepository.findByParticipantsContainingAndParticipantsContaining(senderId,receiverId);
        Conversation conversation;
        if(exitsConver.isPresent()){
            conversation = exitsConver.get();
        }
        else{
            conversation= Conversation.builder()
                    .participants(List.of(senderId,receiverId))
                    .build();
            conversationRepository.save(conversation);
            log.info("Tạo cuộc hội thoại mới thành công");
        }

        conversation.setLastMessage(messages.get(messages.size()-1));
        conversation.setUpdatedAt(new Date());
        conversationRepository.save(conversation);
        List<Message> message2 = new ArrayList<>();
        for(String message:messages){
            Message message1 = Message.builder()
                    .isRead(false)
                    .senderId(senderId)
                    .conversationId(conversation.getId())
                    .type(type)
                    .createdAt(new Date())
                    .content(message)
                    .build();
            messageRepository.save(message1);
            message2.add(message1);
        }
        simpMessagingTemplate.convertAndSendToUser(String.valueOf(receiverId),"/queue/messages",message2);
        log.info("Lưu thành công tin nhắn vào db");


    }


}
