package com.ecommerce.backend.repository;

import com.ecommerce.backend.entity.UserInteraction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface UserInteractionRepository extends JpaRepository<UserInteraction, Long> {
    
    List<UserInteraction> findByUserIdOrderByCreatedAtDesc(Long userId);
    
    List<UserInteraction> findByProductIdOrderByCreatedAtDesc(Long productId);
    
    List<UserInteraction> findByUserIdAndInteractionType(Long userId, UserInteraction.InteractionType type);
    
    @Query("SELECT ui FROM UserInteraction ui WHERE ui.user.id = :userId AND ui.createdAt >= :since ORDER BY ui.createdAt DESC")
    List<UserInteraction> findRecentInteractionsByUser(@Param("userId") Long userId, @Param("since") LocalDateTime since);
    
    @Query("SELECT ui.product.id, COUNT(ui) as interactionCount FROM UserInteraction ui " +
           "WHERE ui.interactionType = :type GROUP BY ui.product.id ORDER BY interactionCount DESC")
    List<Object[]> findMostInteractedProducts(@Param("type") UserInteraction.InteractionType type);
    
    @Query("SELECT ui FROM UserInteraction ui WHERE ui.user.id = :userId AND ui.product.id = :productId ORDER BY ui.createdAt DESC")
    List<UserInteraction> findByUserAndProduct(@Param("userId") Long userId, @Param("productId") Long productId);
    
    @Query("SELECT COUNT(ui) FROM UserInteraction ui WHERE ui.product.id = :productId AND ui.interactionType = :type")
    Long countByProductAndType(@Param("productId") Long productId, @Param("type") UserInteraction.InteractionType type);
}
