package com.ecommerce.backend.repository;

import com.ecommerce.backend.entity.ChatConversation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface ChatConversationRepository extends JpaRepository<ChatConversation, Long> {
    
    Optional<ChatConversation> findBySessionId(String sessionId);
    
    List<ChatConversation> findByUserIdOrderByLastMessageAtDesc(Long userId);
    
    List<ChatConversation> findByStatusOrderByLastMessageAtDesc(ChatConversation.ConversationStatus status);
    
    @Query("SELECT cc FROM ChatConversation cc WHERE cc.user.id = :userId AND cc.status = :status ORDER BY cc.lastMessageAt DESC")
    List<ChatConversation> findByUserAndStatus(@Param("userId") Long userId, @Param("status") ChatConversation.ConversationStatus status);
    
    @Query("SELECT cc FROM ChatConversation cc WHERE cc.lastMessageAt < :before AND cc.status = 'ACTIVE'")
    List<ChatConversation> findInactiveConversations(@Param("before") LocalDateTime before);
}
