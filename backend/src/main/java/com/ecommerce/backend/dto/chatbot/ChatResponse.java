package com.ecommerce.backend.dto.chatbot;

import com.ecommerce.backend.dto.ProductDTO;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ChatResponse {
    private String sessionId;
    private String message;
    private List<ProductDTO> suggestedProducts;
    private LocalDateTime timestamp;
    private String conversationStatus;
}
