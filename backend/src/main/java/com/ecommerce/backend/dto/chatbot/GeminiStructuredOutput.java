package com.ecommerce.backend.dto.chatbot;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Structured JSON output format from Gemini API
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class GeminiStructuredOutput {
    @JsonProperty("response")
    private String response;
    
    @JsonProperty("suggested_product_ids")
    private List<Long> suggestedProductIds;
    
    @JsonProperty("intent")
    private String intent;
    
    @JsonProperty("follow_up_questions")
    private List<String> followUpQuestions;
    
    @JsonProperty("confidence")
    private Double confidence;
}
