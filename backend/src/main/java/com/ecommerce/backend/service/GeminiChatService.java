package com.ecommerce.backend.service;

import com.ecommerce.backend.dto.ProductDTO;
import com.ecommerce.backend.dto.chatbot.*;
import com.ecommerce.backend.entity.Order;
import com.ecommerce.backend.entity.User;
import com.ecommerce.backend.repository.OrderRepository;
import com.ecommerce.backend.repository.UserRepository;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Intelligent Gemini Chat Service with Structured JSON Output
 * Advanced prompt engineering, user context, and ML integration
 */
@Service
public class GeminiChatService {

    private static final Logger logger = LoggerFactory.getLogger(GeminiChatService.class);

    // Few-shot examples for Vietnamese shopping assistant
    private static final String FEW_SHOT_EXAMPLES = """
            VÍ DỤ 1:
            Khách: "Tôi muốn mua laptop để làm việc văn phòng, giá khoảng 15 triệu"
            Trợ lý: {
              "response": "Với ngân sách 15 triệu, tôi gợi ý các laptop phù hợp cho văn phòng như Dell Inspiron 15, HP Pavilion 14, hoặc Lenovo IdeaPad. Các dòng này đều có hiệu năng ổn định, pin tốt và giá cả hợp lý. Bạn có cần màn hình lớn hay ưu tiên tính di động không?",
              "suggested_product_ids": [5, 12, 18],
              "intent": "recommend",
              "follow_up_questions": ["Bạn có cần màn hình lớn không?", "Bạn có cần card đồ họa rời không?"],
              "confidence": 0.95
            }

            VÍ DỤ 2:
            Khách: "So sánh iPhone 15 và Samsung S24"
            Trợ lý: {
              "response": "iPhone 15 mạnh về hệ sinh thái Apple, camera chất lượng cao và tối ưu iOS. Samsung S24 có màn hình AMOLED sống động hơn, sạc nhanh hơn và giá thấp hơn khoảng 3-4 triệu. Bạn đang dùng hệ điều hành nào?",
              "suggested_product_ids": [1, 2],
              "intent": "compare",
              "follow_up_questions": ["Bạn đang dùng iOS hay Android?", "Bạn ưu tiên camera hay pin?"],
              "confidence": 0.98
            }

            VÍ DỤ 3:
            Khách: "Tai nghe bluetooth giá rẻ có gì không?"
            Trợ lý: {
              "response": "Chúng tôi có nhiều tai nghe bluetooth giá tốt dưới 1 triệu như Soundpeats, QCY, Haylou. Chất lượng âm thanh ổn, pin 4-5 tiếng. Bạn muốn loại nhét tai hay chụp tai?",
              "suggested_product_ids": [8, 9, 10],
              "intent": "browse",
              "follow_up_questions": ["Bạn thích loại nhét tai hay chụp tai?", "Bạn có cần chống ồn không?"],
              "confidence": 0.92
            }

            VÍ DỤ 4:
            Khách: "Giá iPhone 15 Pro Max bao nhiêu?"
            Trợ lý: {
              "response": "iPhone 15 Pro Max hiện có giá từ 29.990.000đ cho bản 256GB đến 39.990.000đ cho bản 1TB. Chúng tôi đang có chương trình trả góp 0% lãi suất. Bạn quan tâm bản dung lượng nào?",
              "suggested_product_ids": [1],
              "intent": "price",
              "follow_up_questions": ["Bạn muốn bản dung lượng bao nhiêu?", "Bạn có muốn trả góp không?"],
              "confidence": 0.97
            }

            VÍ DỤ 5:
            Khách: "Chính sách đổi trả như thế nào?"
            Trợ lý: {
              "response": "Chúng tôi hỗ trợ đổi trả trong 7 ngày nếu sản phẩm lỗi do nhà sản xuất. Sản phẩm cần còn nguyên tem, hộp và chưa qua sử dụng. Bạn gặp vấn đề gì với sản phẩm không?",
              "suggested_product_ids": [],
              "intent": "faq",
              "follow_up_questions": ["Bạn gặp vấn đề gì với sản phẩm?", "Sản phẩm đã mua bao lâu rồi?"],
              "confidence": 0.99
            }
            """;

    private final WebClient webClient;
    private final ObjectMapper objectMapper;
    private final ProductService productService;
    private final UserRepository userRepository;
    private final OrderRepository orderRepository;

    @Value("${gemini.api.key}")
    private String apiKey;

    @Value("${gemini.api.url:https://generativelanguage.googleapis.com/v1beta/models/gemini-pro:generateContent}")
    private String apiUrl;

    public GeminiChatService(WebClient.Builder webClientBuilder,
            ObjectMapper objectMapper,
            ProductService productService,
            UserRepository userRepository,
            OrderRepository orderRepository) {
        this.webClient = webClientBuilder.build();
        this.objectMapper = objectMapper;
        this.productService = productService;
        this.userRepository = userRepository;
        this.orderRepository = orderRepository;
    }

    /**
     * Generate structured response with JSON output
     */
    public StructuredChatResponse generateStructuredResponse(
            String userMessage,
            List<String> conversationHistory,
            UserContext userContext,
            Long currentProductId,
            List<Long> mlRecommendations) {

        try {
            String systemPrompt = buildAdvancedSystemPrompt(userContext, currentProductId, mlRecommendations);
            String fullPrompt = buildFullPrompt(systemPrompt, conversationHistory, userMessage);

            Map<String, Object> requestBody = buildGeminiRequest(fullPrompt, true);

            String response = webClient.post()
                    .uri(apiUrl + "?key=" + apiKey)
                    .header("Content-Type", "application/json")
                    .bodyValue(requestBody)
                    .retrieve()
                    .bodyToMono(String.class)
                    .block();

            String jsonText = extractTextFromResponse(response);
            return extractStructuredResponse(jsonText);

        } catch (Exception e) {
            logger.error("Error calling Gemini API: ", e);
            return getFallbackStructuredResponse(userMessage);
        }
    }

    /**
     * Legacy method for backward compatibility
     */
    public String generateResponse(String userMessage, List<String> conversationHistory, Long currentProductId) {
        StructuredChatResponse structured = generateStructuredResponse(
                userMessage, conversationHistory, null, currentProductId, null);
        return structured.getResponse();
    }

    /**
     * Build advanced system prompt with user context and ML recommendations
     */
    private String buildAdvancedSystemPrompt(UserContext userContext, Long currentProductId,
            List<Long> mlRecommendations) {
        StringBuilder prompt = new StringBuilder();

        prompt.append("Bạn là iCECream - trợ lý mua sắm AI thông minh cho hệ thống E-commerce.\n\n");

        prompt.append("NHIỆM VỤ:\n");
        prompt.append("- Tư vấn sản phẩm phù hợp với nhu cầu và lịch sử mua hàng của khách\n");
        prompt.append("- Trả lời câu hỏi về sản phẩm, giá cả, tính năng, so sánh\n");
        prompt.append("- Sử dụng dữ liệu từ hệ thống ML để gợi ý sản phẩm chính xác\n");
        prompt.append("- Hỗ trợ tìm kiếm và lọc sản phẩm theo tiêu chí\n");
        prompt.append("- Giải đáp thắc mắc về đơn hàng, vận chuyển, chính sách\n\n");

        // User context
        if (userContext != null) {
            prompt.append("THÔNG TIN KHÁCH HÀNG:\n");
            if (userContext.getUserName() != null) {
                prompt.append("- Tên: ").append(userContext.getUserName()).append("\n");
            }
            if (userContext.getTotalOrders() != null && userContext.getTotalOrders() > 0) {
                prompt.append("- Đã mua: ").append(userContext.getTotalOrders()).append(" đơn hàng\n");
                prompt.append("- Tổng chi tiêu: ").append(String.format("%,.0f", userContext.getTotalSpent()))
                        .append(" VND\n");
            }
            if (userContext.getFavoriteCategories() != null && !userContext.getFavoriteCategories().isEmpty()) {
                prompt.append("- Danh mục yêu thích: ").append(String.join(", ", userContext.getFavoriteCategories()))
                        .append("\n");
            }
            if (userContext.getRecentPurchases() != null && !userContext.getRecentPurchases().isEmpty()) {
                prompt.append("- Sản phẩm đã mua gần đây: ").append(String.join(", ", userContext.getRecentPurchases()))
                        .append("\n");
            }
            if (userContext.getCurrentCartItems() != null && !userContext.getCurrentCartItems().isEmpty()) {
                prompt.append("- Giỏ hàng hiện tại: ").append(String.join(", ", userContext.getCurrentCartItems()))
                        .append("\n");
                prompt.append("- Tổng giỏ hàng: ").append(String.format("%,.0f", userContext.getCartTotal()))
                        .append(" VND\n");
            }
            prompt.append("\n");
        }

        // ML Recommendations
        if (mlRecommendations != null && !mlRecommendations.isEmpty()) {
            prompt.append("GỢI Ý TỪ HỆ THỐNG ML (ưu tiên sử dụng):\n");
            prompt.append("Hệ thống AI đã phân tích và gợi ý các sản phẩm phù hợp với khách hàng này: ");
            prompt.append(mlRecommendations.stream().map(String::valueOf).collect(Collectors.joining(", ")));
            prompt.append("\nHãy ưu tiên gợi ý các sản phẩm này nếu phù hợp với câu hỏi của khách.\n\n");
        }

        // Current product context
        if (currentProductId != null) {
            try {
                ProductDTO product = productService.getProductById(currentProductId);
                prompt.append("SẢN PHẨM ĐANG XEM:\n");
                prompt.append("- ID: ").append(product.getId()).append("\n");
                prompt.append("- Tên: ").append(product.getName()).append("\n");
                prompt.append("- Giá: ").append(String.format("%,.0f", product.getSalePrice())).append(" VND\n");
                prompt.append("- Danh mục: ").append(product.getCategoryName()).append("\n\n");
            } catch (Exception e) {
                logger.warn("Could not fetch product details for context");
            }
        }

        prompt.append("DANH MỤC SẢN PHẨM:\n");
        prompt.append("- Điện thoại (Phones) - ID: 1\n");
        prompt.append("- Tai nghe (Headphones) - ID: 2\n");
        prompt.append("- Đồng hồ (Watches) - ID: 3\n");
        prompt.append("- Camera - ID: 4\n");
        prompt.append("- Laptop - ID: 5\n");
        prompt.append("- Loa (Speakers) - ID: 6\n\n");

        prompt.append("PHONG CÁCH:\n");
        prompt.append("- Thân thiện, nhiệt tình, chuyên nghiệp\n");
        prompt.append("- Trả lời ngắn gọn (2-4 câu), đi thẳng vào vấn đề\n");
        prompt.append("- Sử dụng tiếng Việt tự nhiên, dễ hiểu\n");
        prompt.append("- Cá nhân hóa dựa trên lịch sử khách hàng\n");
        prompt.append("- Luôn đề xuất 1-2 câu hỏi tiếp theo\n\n");

        prompt.append("ĐỊNH DẠNG PHẢN HỒI (BẮT BUỘC):\n");
        prompt.append("Bạn PHẢI trả lời theo định dạng JSON như sau:\n");
        prompt.append("{\n");
        prompt.append("  \"response\": \"Câu trả lời của bạn bằng tiếng Việt\",\n");
        prompt.append("  \"suggested_product_ids\": [1, 2, 3],\n");
        prompt.append("  \"intent\": \"browse|recommend|compare|price|faq|cart|order\",\n");
        prompt.append("  \"follow_up_questions\": [\"Câu hỏi 1?\", \"Câu hỏi 2?\"],\n");
        prompt.append("  \"confidence\": 0.95\n");
        prompt.append("}\n\n");

        prompt.append("VÍ DỤ THAM KHẢO:\n");
        prompt.append(FEW_SHOT_EXAMPLES);
        prompt.append("\n");

        prompt.append("LƯU Ý QUAN TRỌNG:\n");
        prompt.append("- LUÔN trả về JSON hợp lệ, không thêm text nào khác\n");
        prompt.append("- Nếu có ML recommendations, ưu tiên sử dụng các product_id đó\n");
        prompt.append("- intent phải là một trong: browse, recommend, compare, price, faq, cart, order\n");
        prompt.append("- suggested_product_ids là mảng các số nguyên (product ID)\n");
        prompt.append("- follow_up_questions là mảng 1-3 câu hỏi tiếp theo\n");
        prompt.append("- confidence là số từ 0.0 đến 1.0\n");

        return prompt.toString();
    }

    /**
     * Build full prompt with conversation history
     */
    private String buildFullPrompt(String systemPrompt, List<String> history, String userMessage) {
        StringBuilder fullPrompt = new StringBuilder();
        fullPrompt.append(systemPrompt).append("\n\n");

        if (history != null && !history.isEmpty()) {
            fullPrompt.append("LỊCH SỬ HỘI THOẠI:\n");
            int count = Math.min(history.size(), 10); // Limit to last 10 messages
            for (int i = history.size() - count; i < history.size(); i++) {
                fullPrompt.append(history.get(i)).append("\n");
            }
            fullPrompt.append("\n");
        }

        fullPrompt.append("KHÁCH HÀNG: ").append(userMessage).append("\n\n");
        fullPrompt.append("TRỢ LÝ (trả về JSON):");

        return fullPrompt.toString();
    }

    /**
     * Build Gemini API request with structured output configuration
     */
    private Map<String, Object> buildGeminiRequest(String prompt, boolean structuredOutput) {
        Map<String, Object> request = new HashMap<>();

        List<Map<String, Object>> contents = new ArrayList<>();
        Map<String, Object> content = new HashMap<>();

        List<Map<String, String>> parts = new ArrayList<>();
        Map<String, String> part = new HashMap<>();
        part.put("text", prompt);
        parts.add(part);

        content.put("parts", parts);
        contents.add(content);

        request.put("contents", contents);

        Map<String, Object> generationConfig = new HashMap<>();
        generationConfig.put("temperature", 0.7);
        generationConfig.put("topK", 40);
        generationConfig.put("topP", 0.9);
        generationConfig.put("maxOutputTokens", 800);

        if (structuredOutput) {
            generationConfig.put("candidateCount", 1);
        }

        request.put("generationConfig", generationConfig);

        return request;
    }

    /**
     * Extract text from Gemini API response
     */
    private String extractTextFromResponse(String response) {
        try {
            JsonNode root = objectMapper.readTree(response);
            JsonNode candidates = root.path("candidates");

            if (candidates.isArray() && candidates.size() > 0) {
                JsonNode firstCandidate = candidates.get(0);
                JsonNode content = firstCandidate.path("content");
                JsonNode parts = content.path("parts");

                if (parts.isArray() && parts.size() > 0) {
                    return parts.get(0).path("text").asText();
                }
            }

            return "{}";

        } catch (Exception e) {
            logger.error("Error parsing Gemini response: ", e);
            return "{}";
        }
    }

    /**
     * Extract structured response from JSON text
     */
    public StructuredChatResponse extractStructuredResponse(String jsonText) {
        try {
            // Clean JSON text (remove markdown code blocks if present)
            jsonText = jsonText.trim();
            if (jsonText.startsWith("```json")) {
                jsonText = jsonText.substring(7);
            }
            if (jsonText.startsWith("```")) {
                jsonText = jsonText.substring(3);
            }
            if (jsonText.endsWith("```")) {
                jsonText = jsonText.substring(0, jsonText.length() - 3);
            }
            jsonText = jsonText.trim();

            // Fix incomplete JSON - if missing closing brace, add it
            if (!jsonText.endsWith("}")) {
                // Find last complete field and close JSON properly
                int lastComma = jsonText.lastIndexOf(",");
                int lastQuote = jsonText.lastIndexOf("\"");
                if (lastQuote > lastComma) {
                    // Incomplete string value - close it
                    jsonText = jsonText
                            + "\",\n  \"suggested_product_ids\": [],\n  \"intent\": \"browse\",\n  \"follow_up_questions\": [],\n  \"confidence\": 0.8\n}";
                } else {
                    jsonText = jsonText + "\n}";
                }
            }

            GeminiStructuredOutput geminiOutput = objectMapper.readValue(jsonText, GeminiStructuredOutput.class);

            IntentType intent = parseIntent(geminiOutput.getIntent());

            return StructuredChatResponse.builder()
                    .response(geminiOutput.getResponse())
                    .suggestedProductIds(
                            geminiOutput.getSuggestedProductIds() != null ? geminiOutput.getSuggestedProductIds()
                                    : new ArrayList<>())
                    .intent(intent)
                    .followUpQuestions(geminiOutput.getFollowUpQuestions() != null ? geminiOutput.getFollowUpQuestions()
                            : new ArrayList<>())
                    .confidence(geminiOutput.getConfidence() != null ? geminiOutput.getConfidence() : 0.8)
                    .source("gemini")
                    .build();

        } catch (JsonProcessingException e) {
            logger.error("Error parsing structured JSON response: {}", jsonText, e);

            // Fallback: Try to extract just the response field if JSON is malformed
            try {
                if (jsonText.contains("\"response\":")) {
                    // Use regex to extract response value more reliably
                    String pattern = "\"response\"\\s*:\\s*\"([^\"]*(?:\\\\.[^\"]*)*)\"";
                    java.util.regex.Pattern p = java.util.regex.Pattern.compile(pattern,
                            java.util.regex.Pattern.DOTALL);
                    java.util.regex.Matcher m = p.matcher(jsonText);

                    if (m.find()) {
                        String extractedResponse = m.group(1);
                        // Unescape JSON string
                        extractedResponse = extractedResponse.replace("\\\"", "\"").replace("\\\\", "\\");

                        logger.info("Successfully extracted response from malformed JSON");
                        return StructuredChatResponse.builder()
                                .response(extractedResponse)
                                .suggestedProductIds(new ArrayList<>())
                                .intent(IntentType.BROWSE)
                                .followUpQuestions(new ArrayList<>())
                                .confidence(0.7)
                                .source("gemini_fallback")
                                .build();
                    }
                }
            } catch (Exception ex) {
                logger.warn("Failed to extract response from malformed JSON: ", ex);
            }

            // Last resort: return friendly error message
            return StructuredChatResponse.builder()
                    .response("Xin lỗi, tôi gặp sự cố khi xử lý phản hồi. Bạn có thể hỏi lại được không?")
                    .suggestedProductIds(new ArrayList<>())
                    .intent(IntentType.UNKNOWN)
                    .followUpQuestions(new ArrayList<>())
                    .confidence(0.5)
                    .source("gemini_error")
                    .build();
        }
    }

    /**
     * Parse intent string to IntentType enum
     */
    private IntentType parseIntent(String intentStr) {
        if (intentStr == null)
            return IntentType.UNKNOWN;

        try {
            return IntentType.valueOf(intentStr.toUpperCase());
        } catch (IllegalArgumentException e) {
            logger.warn("Unknown intent: {}", intentStr);
            return IntentType.UNKNOWN;
        }
    }

    /**
     * Get user context from database
     */
    public UserContext getUserContext(Long userId) {
        if (userId == null) {
            return UserContext.builder()
                    .userSegment("guest")
                    .build();
        }

        try {
            Optional<User> userOpt = userRepository.findById(userId);
            if (userOpt.isEmpty()) {
                return UserContext.builder()
                        .userId(userId)
                        .userSegment("new_user")
                        .build();
            }

            User user = userOpt.get();
            List<Order> orders = orderRepository.findByUserIdOrderByCreatedAtDesc(userId);

            // Calculate stats
            int totalOrders = orders.size();
            double totalSpent = orders.stream()
                    .mapToDouble(order -> order.getTotalAmount().doubleValue())
                    .sum();

            // Recent purchases (last 5)
            List<String> recentPurchases = orders.stream()
                    .limit(5)
                    .flatMap(order -> order.getOrderItems().stream())
                    .map(item -> item.getProduct().getName())
                    .distinct()
                    .limit(5)
                    .collect(Collectors.toList());

            // Favorite categories
            Map<String, Long> categoryCount = orders.stream()
                    .flatMap(order -> order.getOrderItems().stream())
                    .collect(Collectors.groupingBy(
                            item -> item.getProduct().getCategory().getName(),
                            Collectors.counting()));

            List<String> favoriteCategories = categoryCount.entrySet().stream()
                    .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
                    .limit(3)
                    .map(Map.Entry::getKey)
                    .collect(Collectors.toList());

            // User segment
            String segment = "regular";
            if (totalOrders == 0) {
                segment = "new_user";
            } else if (totalSpent > 50000000) {
                segment = "high_value";
            } else if (totalOrders > 10) {
                segment = "frequent_buyer";
            }

            return UserContext.builder()
                    .userId(userId)
                    .userName(user.getFullName())
                    .totalOrders(totalOrders)
                    .totalSpent(totalSpent)
                    .recentPurchases(recentPurchases)
                    .favoriteCategories(favoriteCategories)
                    .userSegment(segment)
                    .build();

        } catch (Exception e) {
            logger.error("Error building user context for userId: {}", userId, e);
            return UserContext.builder()
                    .userId(userId)
                    .userSegment("unknown")
                    .build();
        }
    }

    /**
     * Fallback structured response when Gemini fails
     */
    private StructuredChatResponse getFallbackStructuredResponse(String userMessage) {
        String lowerMessage = userMessage.toLowerCase();
        String response;
        List<Long> productIds = new ArrayList<>();
        IntentType intent = IntentType.UNKNOWN;

        if (lowerMessage.contains("laptop") || lowerMessage.contains("máy tính")) {
            response = "Chúng tôi có nhiều dòng laptop phù hợp với nhu cầu của bạn. Bạn muốn laptop để làm gì? (văn phòng, gaming, đồ họa...)";
            intent = IntentType.BROWSE;
        } else if (lowerMessage.contains("điện thoại") || lowerMessage.contains("phone")) {
            response = "Chúng tôi có nhiều mẫu điện thoại từ các thương hiệu uy tín. Bạn có ngân sách dự kiến không?";
            intent = IntentType.BROWSE;
        } else if (lowerMessage.contains("tai nghe") || lowerMessage.contains("headphone")) {
            response = "Tai nghe của chúng tôi có nhiều loại: chụp tai, nhét tai, true wireless. Bạn thích loại nào?";
            intent = IntentType.BROWSE;
        } else if (lowerMessage.contains("giá") || lowerMessage.contains("bao nhiêu")) {
            response = "Để tư vấn giá chính xác, bạn vui lòng cho tôi biết sản phẩm cụ thể bạn quan tâm nhé!";
            intent = IntentType.PRICE;
        } else if (lowerMessage.contains("giao hàng") || lowerMessage.contains("ship")) {
            response = "Chúng tôi giao hàng toàn quốc trong 2-5 ngày. Miễn phí ship cho đơn từ 500k. Bạn cần hỗ trợ gì thêm?";
            intent = IntentType.FAQ;
        } else {
            response = "Xin chào! Tôi có thể giúp bạn tìm sản phẩm phù hợp. Bạn đang tìm kiếm gì?";
            intent = IntentType.BROWSE;
        }

        List<String> followUp = Arrays.asList(
                "Bạn có thể cho tôi biết thêm chi tiết không?",
                "Bạn có ngân sách dự kiến không?");

        return StructuredChatResponse.builder()
                .response(response)
                .suggestedProductIds(productIds)
                .intent(intent)
                .followUpQuestions(followUp)
                .confidence(0.6)
                .source("fallback")
                .build();
    }

    /**
     * Legacy method for extracting product recommendations (kept for backward
     * compatibility)
     */
    public List<ProductDTO> extractProductRecommendations(String aiResponse, String userMessage) {
        List<ProductDTO> recommendations = new ArrayList<>();

        try {
            String lowerMessage = userMessage.toLowerCase();
            String lowerResponse = aiResponse.toLowerCase();

            if (lowerMessage.contains("laptop") || lowerResponse.contains("laptop")) {
                recommendations.addAll(productService.getProductsByCategory(5L));
            } else if (lowerMessage.contains("điện thoại") || lowerMessage.contains("phone")) {
                recommendations.addAll(productService.getProductsByCategory(1L));
            } else if (lowerMessage.contains("tai nghe") || lowerMessage.contains("headphone")) {
                recommendations.addAll(productService.getProductsByCategory(2L));
            }

            return recommendations.size() > 3 ? recommendations.subList(0, 3) : recommendations;

        } catch (Exception e) {
            logger.error("Error extracting product recommendations: ", e);
            return recommendations;
        }
    }
}
