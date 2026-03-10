package com.example.webapp.repository;

import com.example.webapp.model.ChatMessage;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ChatMessageRepository extends JpaRepository<ChatMessage, Long> {
    // for 1-to-1 chat history between two users (both directions)
    List<ChatMessage> findBySenderAndReceiverOrderBySentAtAsc(String sender, String receiver);
    List<ChatMessage> findByReceiverAndSenderOrderBySentAtAsc(String receiver, String sender);

    // convenience:
    default List<ChatMessage> findConversation(String userA, String userB, ChatMessageRepository repo) {
        // We'll call below from service/controller instead of default method (keeps repo simple)
        throw new UnsupportedOperationException("use service to combine histories");
    }

    List<ChatMessage> findByReceiverOrderBySentAtAsc(String receiver);
}
