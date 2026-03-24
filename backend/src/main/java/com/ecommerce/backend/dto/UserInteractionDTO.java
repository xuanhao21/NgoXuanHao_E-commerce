package com.ecommerce.backend.dto;

import com.ecommerce.backend.entity.UserInteraction;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserInteractionDTO {
    private Long id;
    private Long userId;
    private Long productId;
    private String productName;
    private String interactionType;
    private BigDecimal rating;
    private BigDecimal interactionScore;
    private LocalDateTime createdAt;
    
    public static UserInteractionDTO fromEntity(UserInteraction interaction) {
        UserInteractionDTO dto = new UserInteractionDTO();
        dto.setId(interaction.getId());
        dto.setUserId(interaction.getUser() != null ? interaction.getUser().getId() : null);
        dto.setProductId(interaction.getProduct() != null ? interaction.getProduct().getId() : null);
        dto.setProductName(interaction.getProduct() != null ? interaction.getProduct().getName() : null);
        dto.setInteractionType(interaction.getInteractionType().name());
        dto.setRating(interaction.getRating());
        dto.setInteractionScore(interaction.getInteractionScore());
        dto.setCreatedAt(interaction.getCreatedAt());
        return dto;
    }
}
