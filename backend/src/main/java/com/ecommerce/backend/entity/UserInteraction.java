package com.ecommerce.backend.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "user_interactions")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserInteraction {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id")
    private Product product;
    
    @Column(name = "interaction_type", nullable = false, length = 50)
    @Enumerated(EnumType.STRING)
    private InteractionType interactionType;
    
    @Column(precision = 3, scale = 2)
    private BigDecimal rating;
    
    @Column(name = "interaction_score", nullable = false, precision = 5, scale = 2)
    private BigDecimal interactionScore = BigDecimal.ONE;
    
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        
        if (interactionScore == null) {
            interactionScore = calculateScore();
        }
    }
    
    private BigDecimal calculateScore() {
        return switch (interactionType) {
            case VIEW -> BigDecimal.valueOf(1.0);
            case CART -> BigDecimal.valueOf(3.0);
            case WISHLIST -> BigDecimal.valueOf(2.0);
            case PURCHASE -> BigDecimal.valueOf(5.0);
            case RATING -> rating != null ? rating : BigDecimal.valueOf(3.0);
        };
    }
    
    public enum InteractionType {
        VIEW,
        CART,
        PURCHASE,
        WISHLIST,
        RATING
    }
}
