package com.ecommerce.backend.service;

import com.ecommerce.backend.dto.ProductDTO;
import com.ecommerce.backend.dto.chatbot.*;
import com.ecommerce.backend.entity.ChatConversation;
import com.ecommerce.backend.entity.ChatMessage;
import com.ecommerce.backend.repository.ChatConversationRepository;
import com.ecommerce.backend.repository.ChatMessageRepository;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.reactive.function.client.WebClient;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Intelligent Chatbot Service with ML Integration and Tool Calling Simulation
 */
@Service
@RequiredArgsConstructor
public class ChatbotService {

    private static final Logger logger = LoggerFactory.getLogger(ChatbotService.class);

    private final ChatConversationRepository conversationRepository;
    private final ChatMessageRepository messageRepository;
    private final GeminiChatService geminiChatService;
    private final ProductService productService;
    private final WebClient.Builder webClientBuilder;

    @Value("${ml.service.url:http://localhost:5000}")
    private String mlServiceUrl;

    // Rate limiting
    private final Map<String, Integer> requestCounts = new HashMap<>();
    private final Map<String, LocalDateTime> lastRequestTime = new HashMap<>();
    private static final int MAX_REQUESTS_PER_MINUTE = 20;

    /**
     * Create new chat session
     */
    public String createNewSession(Long userId) {
        String sessionId = UUID.randomUUID().toString();

        ChatConversation conversation = ChatConversation.builder()
                .userId(userId)
                .sessionId(sessionId)
                .startedAt(LocalDateTime.now())
                .lastMessageAt(LocalDateTime.now())
                .status(ChatConversation.ConversationStatus.ACTIVE)
                .metadata(new HashMap<>())
                .build();

        conversationRepository.save(conversation);
        logger.info("Created new chat session: {} for user: {}", sessionId, userId);

        return sessionId;
    }

    /**
     * Send message with intelligent AI response (NEW VERSION)
     */
    @Transactional
    public StructuredChatResponse sendMessageSmart(ChatRequest request) {
        try {
            // Rate limiting check
            if (!checkRateLimit(request.getSessionId())) {
                return StructuredChatResponse.builder()
                        .response("Bạn đang gửi tin nhắn quá nhanh. Vui lòng đợi một chút.")
                        .intent(IntentType.UNKNOWN)
                        .source("rate_limit")
                        .build();
            }

            ChatConversation conversation = getOrCreateConversation(request.getSessionId(), request.getUserId());

            // Save user message
            saveUserMessage(conversation, request.getMessage());

            // Build conversation history
            List<String> conversationHistory = buildConversationHistory(conversation.getId());

            // Get user context
            UserContext userContext = geminiChatService.getUserContext(request.getUserId());

            // TOOL CALLING SIMULATION: Detect intent and category from message
            IntentType detectedIntent = detectIntent(request.getMessage());
            String detectedCategory = detectCategory(request.getMessage());
            List<Long> mlRecommendations = new ArrayList<>();

            // If user mentions specific category, get products from that category
            if (detectedCategory != null) {
                logger.info("Category detected: {} - fetching products", detectedCategory);
                mlRecommendations = getProductsByCategory(detectedCategory, 10);
            } else if (detectedIntent == IntentType.RECOMMEND ||
                    request.getMessage().toLowerCase().contains("gợi ý") ||
                    request.getMessage().toLowerCase().contains("recommend")) {

                logger.info("Intent detected as RECOMMEND - calling ML service");
                mlRecommendations = callMLRecommendationService(request.getUserId(), 10);

                if (!mlRecommendations.isEmpty()) {
                    logger.info("ML service returned {} recommendations", mlRecommendations.size());
                }
            }

            // If user mentions a product, get similar products
            if (request.getCurrentProductId() != null) {
                List<Long> similarProducts = callMLSimilarProducts(request.getCurrentProductId(), 6);
                if (!similarProducts.isEmpty()) {
                    mlRecommendations.addAll(similarProducts);
                }
            }

            // Generate structured response from Gemini with ML context
            StructuredChatResponse structuredResponse = geminiChatService.generateStructuredResponse(
                    request.getMessage(),
                    conversationHistory,
                    userContext,
                    request.getCurrentProductId(),
                    mlRecommendations);

            // Enhance with full product details and ML scores
            // If Gemini didn't return product IDs, use ML recommendations directly
            List<Long> productIdsToEnrich = structuredResponse.getSuggestedProductIds();
            if (productIdsToEnrich == null || productIdsToEnrich.isEmpty()) {
                productIdsToEnrich = mlRecommendations;
                logger.info("Using ML recommendations as Gemini didn't return product IDs");
            }

            List<ProductDTO> enrichedProducts = enrichProductsWithMLScores(
                    productIdsToEnrich,
                    mlRecommendations);
            structuredResponse.setSuggestedProducts(enrichedProducts);

            // Save bot message
            saveBotMessage(conversation, structuredResponse.getResponse());

            // Update conversation
            conversation.setLastMessageAt(LocalDateTime.now());
            conversationRepository.save(conversation);

            return structuredResponse;

        } catch (Exception e) {
            logger.error("Error processing smart chat message: ", e);
            return getFallbackResponse(request.getMessage());
        }
    }

    /**
     * Legacy send message method (backward compatible)
     */
    @Transactional
    public ChatResponse sendMessage(ChatRequest request) {
        StructuredChatResponse smartResponse = sendMessageSmart(request);

        // Convert to legacy format
        ChatResponse legacyResponse = new ChatResponse();
        legacyResponse.setSessionId(request.getSessionId());
        legacyResponse.setMessage(smartResponse.getResponse());
        legacyResponse.setSuggestedProducts(smartResponse.getSuggestedProducts());
        legacyResponse.setTimestamp(LocalDateTime.now());
        legacyResponse.setConversationStatus("ACTIVE");

        return legacyResponse;
    }

    /**
     * Detect user intent from message
     */
    private IntentType detectIntent(String message) {
        String lower = message.toLowerCase();

        if (lower.contains("gợi ý") || lower.contains("recommend") || lower.contains("tư vấn")) {
            return IntentType.RECOMMEND;
        } else if (lower.contains("so sánh") || lower.contains("compare")) {
            return IntentType.COMPARE;
        } else if (lower.contains("giá") || lower.contains("bao nhiêu") || lower.contains("price")) {
            return IntentType.PRICE;
        } else if (lower.contains("giỏ hàng") || lower.contains("cart")) {
            return IntentType.CART;
        } else if (lower.contains("đơn hàng") || lower.contains("order")) {
            return IntentType.ORDER;
        } else if (lower.contains("chính sách") || lower.contains("đổi trả") || lower.contains("giao hàng")) {
            return IntentType.FAQ;
        } else {
            return IntentType.BROWSE;
        }
    }

    /**
     * Detect product category from user message
     */
    private String detectCategory(String message) {
        String lower = message.toLowerCase();

        // Laptop & Gaming (check gaming first as it's more specific)
        if (lower.contains("gaming") || lower.contains("game") || lower.contains("chơi game")) {
            return "laptop"; // Gaming laptops are in laptop category
        }
        if (lower.contains("laptop") || lower.contains("máy tính") || lower.contains("văn phòng")) {
            return "laptop";
        }

        // Phones
        if (lower.contains("điện thoại") || lower.contains("phone") || lower.contains("smartphone") ||
                lower.contains("iphone") || lower.contains("samsung") || lower.contains("xiaomi")) {
            return "phone";
        }

        // Headphones
        if (lower.contains("tai nghe") || lower.contains("headphone") || lower.contains("earphone") ||
                lower.contains("airpod")) {
            return "headphone";
        }

        // Watches
        if (lower.contains("đồng hồ") || lower.contains("watch") || lower.contains("smartwatch")) {
            return "watch";
        }

        // Cameras
        if (lower.contains("camera") || lower.contains("máy ảnh")) {
            return "camera";
        }

        // Speakers
        if (lower.contains("loa") || lower.contains("speaker")) {
            return "speaker";
        }

        return null; // No specific category detected
    }

    /**
     * Get products by category name
     */
    private List<Long> getProductsByCategory(String categoryName, int limit) {
        try {
            // Map category name to category ID
            Long categoryId = getCategoryId(categoryName);
            if (categoryId == null) {
                return new ArrayList<>();
            }

            List<ProductDTO> products = productService.getProductsByCategory(categoryId);
            return products.stream()
                    .limit(limit)
                    .map(ProductDTO::getId)
                    .collect(Collectors.toList());

        } catch (Exception e) {
            logger.error("Error getting products by category: ", e);
            return new ArrayList<>();
        }
    }

    /**
     * Map category name to ID
     */
    private Long getCategoryId(String categoryName) {
        switch (categoryName.toLowerCase()) {
            case "phone":
                return 1L;
            case "headphone":
                return 2L;
            case "watch":
                return 3L;
            case "camera":
                return 4L;
            case "laptop":
                return 5L;
            case "speaker":
                return 6L;
            default:
                return null;
        }
    }

    /**
     * Call ML Recommendation Service for hybrid recommendations
     */
    private List<Long> callMLRecommendationService(Long userId, int limit) {
        if (userId == null) {
            return callMLColdStartService(limit);
        }

        try {
            WebClient webClient = webClientBuilder.build();

            List<Long> recommendations = webClient.get()
                    .uri(mlServiceUrl + "/api/ml/recommend/hybrid/" + userId + "?limit=" + limit + "&diversity=0.7")
                    .retrieve()
                    .bodyToFlux(Long.class)
                    .collectList()
                    .block();

            return recommendations != null ? recommendations : new ArrayList<>();

        } catch (Exception e) {
            logger.error("Error calling ML recommendation service: ", e);
            return new ArrayList<>();
        }
    }

    /**
     * Call ML Cold-start Service for new users
     */
    private List<Long> callMLColdStartService(int limit) {
        try {
            WebClient webClient = webClientBuilder.build();

            List<Long> recommendations = webClient.get()
                    .uri(mlServiceUrl + "/api/ml/recommend/cold-start?limit=" + limit)
                    .retrieve()
                    .bodyToFlux(Long.class)
                    .collectList()
                    .block();

            return recommendations != null ? recommendations : new ArrayList<>();

        } catch (Exception e) {
            logger.error("Error calling ML cold-start service: ", e);
            return new ArrayList<>();
        }
    }

    /**
     * Call ML Similar Products Service
     */
    private List<Long> callMLSimilarProducts(Long productId, int limit) {
        try {
            WebClient webClient = webClientBuilder.build();

            List<Long> similar = webClient.get()
                    .uri(mlServiceUrl + "/api/ml/recommend/similar/" + productId + "?limit=" + limit)
                    .retrieve()
                    .bodyToFlux(Long.class)
                    .collectList()
                    .block();

            return similar != null ? similar : new ArrayList<>();

        } catch (Exception e) {
            logger.error("Error calling ML similar products service: ", e);
            return new ArrayList<>();
        }
    }

    /**
     * Enrich products with ML scores
     */
    private List<ProductDTO> enrichProductsWithMLScores(List<Long> productIds, List<Long> mlRecommendations) {
        if (productIds == null || productIds.isEmpty()) {
            return new ArrayList<>();
        }

        List<ProductDTO> products = new ArrayList<>();

        for (int i = 0; i < Math.min(productIds.size(), 10); i++) {
            Long productId = productIds.get(i);
            try {
                ProductDTO product = productService.getProductById(productId);

                // Calculate ML score based on position in ML recommendations
                double mlScore = 0.0;
                if (mlRecommendations.contains(productId)) {
                    int mlPosition = mlRecommendations.indexOf(productId);
                    mlScore = 1.0 - (mlPosition * 0.1); // Higher score for earlier positions
                }

                // Add ML score to product metadata (if ProductDTO supports it)
                // For now, we just add the product
                products.add(product);

            } catch (Exception e) {
                logger.warn("Could not fetch product {}: {}", productId, e.getMessage());
            }
        }

        return products;
    }

    /**
     * Get conversation history summary
     */
    public Map<String, Object> getConversationSummary(String sessionId) {
        try {
            ChatConversation conversation = conversationRepository.findBySessionId(sessionId)
                    .orElseThrow(() -> new RuntimeException("Conversation not found"));

            List<ChatMessage> messages = messageRepository
                    .findByConversationIdOrderByCreatedAtAsc(conversation.getId());

            int userMessageCount = (int) messages.stream()
                    .filter(m -> m.getSender() == ChatMessage.MessageSender.USER)
                    .count();

            int botMessageCount = (int) messages.stream()
                    .filter(m -> m.getSender() == ChatMessage.MessageSender.BOT)
                    .count();

            // Extract mentioned products
            Set<String> mentionedProducts = new HashSet<>();
            for (ChatMessage msg : messages) {
                String text = msg.getMessage().toLowerCase();
                if (text.contains("laptop"))
                    mentionedProducts.add("Laptop");
                if (text.contains("phone") || text.contains("điện thoại"))
                    mentionedProducts.add("Điện thoại");
                if (text.contains("headphone") || text.contains("tai nghe"))
                    mentionedProducts.add("Tai nghe");
            }

            Map<String, Object> summary = new HashMap<>();
            summary.put("sessionId", sessionId);
            summary.put("userId", conversation.getUserId());
            summary.put("startedAt", conversation.getStartedAt());
            summary.put("lastMessageAt", conversation.getLastMessageAt());
            summary.put("totalMessages", messages.size());
            summary.put("userMessages", userMessageCount);
            summary.put("botMessages", botMessageCount);
            summary.put("mentionedProducts", mentionedProducts);
            summary.put("status", conversation.getStatus());

            return summary;

        } catch (Exception e) {
            logger.error("Error getting conversation summary: ", e);
            throw new RuntimeException("Failed to get conversation summary");
        }
    }

    /**
     * Get chat history
     */
    public List<ChatMessageDTO> getChatHistory(String sessionId) {
        try {
            ChatConversation conversation = conversationRepository.findBySessionId(sessionId)
                    .orElseThrow(() -> new RuntimeException("Conversation not found"));

            List<ChatMessage> messages = messageRepository
                    .findByConversationIdOrderByCreatedAtAsc(conversation.getId());

            return messages.stream()
                    .map(msg -> ChatMessageDTO.builder()
                            .sender(msg.getSender().name().toLowerCase())
                            .message(msg.getMessage())
                            .timestamp(msg.getCreatedAt())
                            .build())
                    .collect(Collectors.toList());

        } catch (Exception e) {
            logger.error("Error getting chat history: ", e);
            return new ArrayList<>();
        }
    }

    /**
     * Rate limiting check
     */
    private boolean checkRateLimit(String sessionId) {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime lastRequest = lastRequestTime.get(sessionId);

        if (lastRequest == null || lastRequest.plusMinutes(1).isBefore(now)) {
            // Reset counter
            requestCounts.put(sessionId, 1);
            lastRequestTime.put(sessionId, now);
            return true;
        }

        int count = requestCounts.getOrDefault(sessionId, 0);
        if (count >= MAX_REQUESTS_PER_MINUTE) {
            return false;
        }

        requestCounts.put(sessionId, count + 1);
        return true;
    }

    /**
     * Fallback response when all systems fail
     */
    private StructuredChatResponse getFallbackResponse(String userMessage) {
        return StructuredChatResponse.builder()
                .response("Xin lỗi, hệ thống đang bận. Tôi có thể giúp bạn tìm sản phẩm phù hợp. Bạn đang tìm kiếm gì?")
                .suggestedProductIds(new ArrayList<>())
                .intent(IntentType.UNKNOWN)
                .followUpQuestions(Arrays.asList("Bạn đang tìm sản phẩm gì?", "Bạn có ngân sách dự kiến không?"))
                .confidence(0.5)
                .source("fallback")
                .build();
    }

    // Helper methods

    private ChatConversation getOrCreateConversation(String sessionId, Long userId) {
        return conversationRepository.findBySessionId(sessionId)
                .orElseGet(() -> {
                    ChatConversation newConversation = ChatConversation.builder()
                            .userId(userId)
                            .sessionId(sessionId)
                            .startedAt(LocalDateTime.now())
                            .lastMessageAt(LocalDateTime.now())
                            .status(ChatConversation.ConversationStatus.ACTIVE)
                            .metadata(new HashMap<>())
                            .build();
                    return conversationRepository.save(newConversation);
                });
    }

    private void saveUserMessage(ChatConversation conversation, String message) {
        ChatMessage chatMessage = ChatMessage.builder()
                .conversation(conversation)
                .sender(ChatMessage.MessageSender.USER)
                .message(message)
                .createdAt(LocalDateTime.now())
                .metadata(new HashMap<>())
                .build();

        messageRepository.save(chatMessage);
    }

    private void saveBotMessage(ChatConversation conversation, String message) {
        ChatMessage chatMessage = ChatMessage.builder()
                .conversation(conversation)
                .sender(ChatMessage.MessageSender.BOT)
                .message(message)
                .createdAt(LocalDateTime.now())
                .metadata(new HashMap<>())
                .build();

        messageRepository.save(chatMessage);
    }

    private List<String> buildConversationHistory(Long conversationId) {
        List<ChatMessage> messages = messageRepository.findByConversationIdOrderByCreatedAtAsc(conversationId);

        return messages.stream()
                .map(msg -> {
                    String sender = msg.getSender() == ChatMessage.MessageSender.USER ? "KHÁCH" : "TRỢ LÝ";
                    return sender + ": " + msg.getMessage();
                })
                .collect(Collectors.toList());
    }
}
