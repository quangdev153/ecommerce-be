package ecommerce.chatservice.repository;

import ecommerce.chatservice.entity.Conversation;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ConversationRepository extends MongoRepository<Conversation,String> {
    Page<Conversation> findByParticipantsContainingOrderByUpdatedAtDesc(Long userId, Pageable pageable);
    Optional<Conversation> findByParticipantsContainingAndParticipantsContaining(Long userId, Long partnerId);
}
