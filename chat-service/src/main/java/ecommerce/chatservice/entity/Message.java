package ecommerce.chatservice.entity;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.Date;

@Document(collection = "messages")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class Message {
        @Id
        private String id;

        private String conversationId; // thuộc phòng chat nào
        private Long senderId;
        private String content;
        private String type; // Text/image
        private Boolean isRead = false;
        private Date createdAt;
}
