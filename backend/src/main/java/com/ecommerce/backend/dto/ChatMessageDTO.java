package com.ecommerce.backend.dto;

import com.ecommerce.backend.entity.ChatMessage;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ChatMessageDTO {
    private Long id;
    private String sender;
    private String message;
    private Map<String, Object> metadata;
    private LocalDateTime createdAt;
    private List<ProductDTO> suggestedProducts;
    
    public static ChatMessageDTO fromEntity(ChatMessage chatMessage) {
        ChatMessageDTO dto = new ChatMessageDTO();
        dto.setId(chatMessage.getId());
        dto.setSender(chatMessage.getSender().name().toLowerCase());
        dto.setMessage(chatMessage.getMessage());
        dto.setMetadata(chatMessage.getMetadata());
        dto.setCreatedAt(chatMessage.getCreatedAt());
        return dto;
    }
}
