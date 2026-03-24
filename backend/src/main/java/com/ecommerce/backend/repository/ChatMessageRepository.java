package com.ecommerce.backend.repository;

import com.ecommerce.backend.entity.ChatMessage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ChatMessageRepository extends JpaRepository<ChatMessage, Long> {
    
    List<ChatMessage> findByConversationIdOrderByCreatedAtAsc(Long conversationId);
    
    @Query("SELECT cm FROM ChatMessage cm WHERE cm.conversation.sessionId = :sessionId ORDER BY cm.createdAt ASC")
    List<ChatMessage> findBySessionId(@Param("sessionId") String sessionId);
    
    @Query("SELECT cm FROM ChatMessage cm WHERE cm.conversation.id = :conversationId ORDER BY cm.createdAt DESC")
    List<ChatMessage> findRecentMessagesByConversation(@Param("conversationId") Long conversationId);
    
    @Query("SELECT COUNT(cm) FROM ChatMessage cm WHERE cm.conversation.id = :conversationId")
    Long countByConversation(@Param("conversationId") Long conversationId);
}
