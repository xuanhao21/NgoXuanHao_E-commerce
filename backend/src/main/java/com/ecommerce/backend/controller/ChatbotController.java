package com.ecommerce.backend.controller;

import com.ecommerce.backend.dto.ApiResponse;
import com.ecommerce.backend.dto.chatbot.*;
import com.ecommerce.backend.service.ChatbotService;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Intelligent Chatbot Controller with Smart AI Endpoints
 */
@RestController
@RequestMapping("/api/v1/chatbot")
@CrossOrigin(origins = { "http://localhost:3000", "http://localhost:3001" })
@RequiredArgsConstructor
public class ChatbotController {

    private static final Logger logger = LoggerFactory.getLogger(ChatbotController.class);
    private final ChatbotService chatbotService;

    /**
     * NEW: Smart message endpoint with structured response
     */
    @PostMapping("/message/smart")
    public ResponseEntity<ApiResponse<StructuredChatResponse>> sendMessageSmart(@RequestBody ChatRequest request) {
        logger.info("Smart message request for session: {}", request.getSessionId());
        
        StructuredChatResponse response = chatbotService.sendMessageSmart(request);
        return ResponseEntity.ok(new ApiResponse<>(true, "Smart chatbot response", response));
    }

    /**
     * Legacy message endpoint (backward compatible)
     */
    @PostMapping("/message")
    public ResponseEntity<ApiResponse<ChatResponse>> sendMessage(@RequestBody ChatRequest request) {
        logger.info("Legacy message request for session: {}", request.getSessionId());
        
        ChatResponse response = chatbotService.sendMessage(request);
        return ResponseEntity.ok(new ApiResponse<>(true, "Chatbot response", response));
    }

    /**
     * Get conversation history
     */
    @GetMapping("/conversation/{sessionId}")
    public ResponseEntity<ApiResponse<List<ChatMessageDTO>>> getChatHistory(
            @PathVariable String sessionId) {
        
        List<ChatMessageDTO> history = chatbotService.getChatHistory(sessionId);
        return ResponseEntity.ok(new ApiResponse<>(true, "Chat history retrieved", history));
    }

    /**
     * NEW: Get conversation summary with analytics
     */
    @GetMapping("/history/{sessionId}/summary")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getConversationSummary(
            @PathVariable String sessionId) {
        
        Map<String, Object> summary = chatbotService.getConversationSummary(sessionId);
        return ResponseEntity.ok(new ApiResponse<>(true, "Conversation summary", summary));
    }

    /**
     * Create new conversation
     */
    @PostMapping("/conversation/new")
    public ResponseEntity<ApiResponse<Map<String, String>>> createNewConversation(
            @RequestParam(required = false) Long userId) {
        
        String sessionId = chatbotService.createNewSession(userId);
        Map<String, String> result = new HashMap<>();
        result.put("sessionId", sessionId);
        
        return ResponseEntity.ok(new ApiResponse<>(true, "New chat session created", result));
    }

    /**
     * Health check
     */
    @GetMapping("/health")
    public ResponseEntity<ApiResponse<Map<String, String>>> healthCheck() {
        Map<String, String> health = new HashMap<>();
        health.put("status", "healthy");
        health.put("service", "Intelligent Chatbot (iCECream)");
        health.put("version", "2.0");
        health.put("features", "ML Integration, Structured JSON, Advanced Prompting");
        
        return ResponseEntity.ok(new ApiResponse<>(true, "Chatbot service is running", health));
    }
}
