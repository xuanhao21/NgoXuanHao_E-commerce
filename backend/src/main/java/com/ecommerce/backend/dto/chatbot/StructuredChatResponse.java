package com.ecommerce.backend.dto.chatbot;

import com.ecommerce.backend.dto.ProductDTO;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Structured response from Gemini AI with parsed intent and recommendations
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StructuredChatResponse {
    private String response;                    // AI text response
    private List<Long> suggestedProductIds;     // Product IDs from Gemini
    private IntentType intent;                  // Detected user intent
    private List<ProductDTO> suggestedProducts; // Full product details with ML scores
    private List<String> followUpQuestions;     // Suggested follow-up questions
    private Double confidence;                  // Confidence score for intent detection
    private String source;                      // "gemini", "ml", "fallback"
}
