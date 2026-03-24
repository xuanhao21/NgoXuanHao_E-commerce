package com.ecommerce.backend.controller;

import com.ecommerce.backend.dto.ApiResponse;
import com.ecommerce.backend.dto.ProductDTO;
import com.ecommerce.backend.dto.RecommendationRequest;
import com.ecommerce.backend.dto.UserInteractionDTO;
import com.ecommerce.backend.dto.HybridRecommendationDTO;
import com.ecommerce.backend.service.RecommendationService;
import com.ecommerce.backend.service.UserInteractionService;
import com.ecommerce.backend.service.ProductService;
import com.ecommerce.backend.repository.ProductRepository;
import com.ecommerce.backend.entity.Product;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.core.ParameterizedTypeReference;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/recommendations")
@CrossOrigin(origins = { "http://localhost:3000", "http://localhost:3001" })
public class RecommendationController {

    private static final Logger logger = LoggerFactory.getLogger(RecommendationController.class);

    private final RecommendationService recommendationService;
    private final UserInteractionService interactionService;
    private final WebClient webClient;
    private final ProductService productService;
    private final ProductRepository productRepository;

    @Value("${ml.service.url:http://localhost:5000}")
    private String mlServiceUrl;

    @Value("${ml.service.enabled:true}")
    private boolean mlServiceEnabled;

    public RecommendationController(RecommendationService recommendationService,
            UserInteractionService interactionService,
            WebClient.Builder webClientBuilder,
            ProductService productService,
            ProductRepository productRepository) {
        this.recommendationService = recommendationService;
        this.interactionService = interactionService;
        this.webClient = webClientBuilder.build();
        this.productService = productService;
        this.productRepository = productRepository;
    }

    @GetMapping("/for-you")
    public ResponseEntity<ApiResponse<List<ProductDTO>>> getPersonalizedRecommendations(
            @RequestParam(required = false) Long userId,
            @RequestParam(defaultValue = "10") int limit) {

        if (userId == null) {
            List<ProductDTO> trending = recommendationService.getTrendingProducts(limit);
            return ResponseEntity.ok(new ApiResponse<>(true, "Trending products", trending));
        }

        List<ProductDTO> recommendations = recommendationService.getRecommendationsForUser(userId, limit);
        return ResponseEntity.ok(new ApiResponse<>(true, "Personalized recommendations", recommendations));
    }

    @GetMapping("/similar/{productId}")
    public ResponseEntity<ApiResponse<List<ProductDTO>>> getSimilarProducts(
            @PathVariable Long productId,
            @RequestParam(defaultValue = "6") int limit) {

        List<ProductDTO> similar = recommendationService.getSimilarProducts(productId, limit);
        return ResponseEntity.ok(new ApiResponse<>(true, "Similar products", similar));
    }

    @GetMapping("/trending")
    public ResponseEntity<ApiResponse<List<ProductDTO>>> getTrendingProducts(
            @RequestParam(defaultValue = "10") int limit) {

        List<ProductDTO> trending = recommendationService.getTrendingProducts(limit);
        return ResponseEntity.ok(new ApiResponse<>(true, "Trending products", trending));
    }

    @PostMapping("/track")
    public ResponseEntity<ApiResponse<UserInteractionDTO>> trackInteraction(
            @RequestBody RecommendationRequest request) {

        UserInteractionDTO interaction = interactionService.trackInteraction(
                request.getUserId(),
                request.getProductId(),
                request.getInteractionType());

        return ResponseEntity.ok(new ApiResponse<>(true, "Interaction tracked", interaction));
    }

    @GetMapping("/user/{userId}/interactions")
    public ResponseEntity<ApiResponse<List<UserInteractionDTO>>> getUserInteractions(
            @PathVariable Long userId,
            @RequestParam(defaultValue = "30") int days) {

        List<UserInteractionDTO> interactions = interactionService.getRecentUserInteractions(userId, days);
        return ResponseEntity.ok(new ApiResponse<>(true, "User interaction history", interactions));
    }

    @GetMapping("/hybrid/{userId}")
    public ResponseEntity<ApiResponse<List<HybridRecommendationDTO>>> getHybridRecommendations(
            @PathVariable Long userId,
            @RequestParam(defaultValue = "10") int limit,
            @RequestParam(defaultValue = "0.7") double diversity) {

        if (!mlServiceEnabled) {
            List<ProductDTO> fallback = recommendationService.getRecommendationsForUser(userId, limit);
            List<HybridRecommendationDTO> hybridDTOs = fallback.stream()
                    .map(this::convertToHybridDTO)
                    .collect(Collectors.toList());
            return ResponseEntity.ok(new ApiResponse<>(true, "Recommendations (ML service disabled)", hybridDTOs));
        }

        try {
            String url = mlServiceUrl + "/api/ml/recommend/hybrid/" + userId + "?limit=" + limit + "&diversity="
                    + diversity;

            @SuppressWarnings("unchecked")
            List<Map<String, Object>> mlResponse = webClient.get()
                    .uri(url)
                    .retrieve()
                    .bodyToFlux(new ParameterizedTypeReference<Map<String, Object>>() {
                    })
                    .collectList()
                    .block();

            if (mlResponse != null && !mlResponse.isEmpty()) {
                // Enrich with full product data from DB
                List<Long> productIds = mlResponse.stream()
                        .map(m -> ((Number) m.get("product_id")).longValue())
                        .collect(Collectors.toList());

                Map<Long, Product> productMap = productRepository.findAllById(productIds).stream()
                        .collect(Collectors.toMap(Product::getId, p -> p));

                List<HybridRecommendationDTO> recommendations = mlResponse.stream()
                        .map(mlData -> mapMLResponseToDTO(mlData, productMap))
                        .filter(dto -> dto != null)
                        .collect(Collectors.toList());

                return ResponseEntity.ok(new ApiResponse<>(true, "Hybrid ML recommendations", recommendations));
            }

        } catch (Exception e) {
            logger.error("Error calling ML hybrid service: ", e);
        }

        List<ProductDTO> fallback = recommendationService.getRecommendationsForUser(userId, limit);
        List<HybridRecommendationDTO> hybridDTOs = fallback.stream()
                .map(this::convertToHybridDTO)
                .collect(Collectors.toList());
        return ResponseEntity.ok(new ApiResponse<>(true, "Recommendations (fallback)", hybridDTOs));
    }

    @GetMapping("/similar-ml/{productId}")
    public ResponseEntity<ApiResponse<List<HybridRecommendationDTO>>> getSimilarProductsML(
            @PathVariable Long productId,
            @RequestParam(defaultValue = "6") int limit) {

        if (!mlServiceEnabled) {
            List<ProductDTO> fallback = recommendationService.getSimilarProducts(productId, limit);
            List<HybridRecommendationDTO> hybridDTOs = fallback.stream()
                    .map(this::convertToHybridDTO)
                    .collect(Collectors.toList());
            return ResponseEntity.ok(new ApiResponse<>(true, "Similar products (ML disabled)", hybridDTOs));
        }

        try {
            String url = mlServiceUrl + "/api/ml/recommend/similar/" + productId + "?limit=" + limit;

            @SuppressWarnings("unchecked")
            List<Map<String, Object>> mlResponse = webClient.get()
                    .uri(url)
                    .retrieve()
                    .bodyToFlux(new ParameterizedTypeReference<Map<String, Object>>() {
                    })
                    .collectList()
                    .block();

            if (mlResponse != null && !mlResponse.isEmpty()) {
                // Enrich with full product data from DB
                List<Long> productIds = mlResponse.stream()
                        .map(m -> ((Number) m.get("product_id")).longValue())
                        .collect(Collectors.toList());

                Map<Long, Product> productMap = productRepository.findAllById(productIds).stream()
                        .collect(Collectors.toMap(Product::getId, p -> p));

                List<HybridRecommendationDTO> recommendations = mlResponse.stream()
                        .map(mlData -> mapMLResponseToDTO(mlData, productMap))
                        .filter(dto -> dto != null)
                        .collect(Collectors.toList());

                return ResponseEntity.ok(new ApiResponse<>(true, "Similar products with ML scores", recommendations));
            }

        } catch (Exception e) {
            logger.error("Error calling ML similar products service: ", e);
        }

        List<ProductDTO> fallback = recommendationService.getSimilarProducts(productId, limit);
        List<HybridRecommendationDTO> hybridDTOs = fallback.stream()
                .map(this::convertToHybridDTO)
                .collect(Collectors.toList());
        return ResponseEntity.ok(new ApiResponse<>(true, "Similar products (fallback)", hybridDTOs));
    }

    private HybridRecommendationDTO mapMLResponseToDTO(Map<String, Object> mlData, Map<Long, Product> productMap) {
        Long productId = ((Number) mlData.get("product_id")).longValue();
        Product product = productMap.get(productId);

        if (product == null) {
            logger.warn("Product {} not found in database", productId);
            return null;
        }

        try {
            HybridRecommendationDTO dto = new HybridRecommendationDTO();
            dto.setProductId(product.getId());
            dto.setProductName(product.getName());
            dto.setImageUrl(product.getImageUrl());
            dto.setSalePrice(product.getSalePrice() != null ? product.getSalePrice().doubleValue() : null);
            dto.setOriginalPrice(product.getOriginalPrice() != null ? product.getOriginalPrice().doubleValue() : null);
            dto.setRating(product.getRating() != null ? product.getRating().doubleValue() : null);
            dto.setReviewCount(product.getReviewCount());
            dto.setCategoryName(product.getCategory() != null ? product.getCategory().getName() : null);
            dto.setIsFeatured(product.getIsFeatured());
            dto.setIsOnSale(product.getIsOnSale());

            dto.setMlScore(mlData.get("score") != null ? ((Number) mlData.get("score")).doubleValue() : null);
            dto.setSource((String) mlData.get("source"));
            dto.setCfScore(mlData.get("cf_score") != null ? ((Number) mlData.get("cf_score")).doubleValue() : null);
            dto.setContentScore(
                    mlData.get("content_score") != null ? ((Number) mlData.get("content_score")).doubleValue() : null);
            dto.setPopularityScore(
                    mlData.get("popularity_score") != null ? ((Number) mlData.get("popularity_score")).doubleValue()
                            : null);

            return dto;
        } catch (Exception e) {
            logger.error("Error mapping ML response to DTO for product {}: ", productId, e);
            return null;
        }
    }

    private HybridRecommendationDTO convertToHybridDTO(ProductDTO product) {
        HybridRecommendationDTO dto = new HybridRecommendationDTO();
        dto.setProductId(product.getId());
        dto.setProductName(product.getName());
        dto.setImageUrl(product.getImageUrl());
        dto.setSalePrice(product.getSalePrice() != null ? product.getSalePrice().doubleValue() : null);
        dto.setOriginalPrice(product.getOriginalPrice() != null ? product.getOriginalPrice().doubleValue() : null);
        dto.setRating(product.getRating() != null ? product.getRating().doubleValue() : null);
        dto.setReviewCount(product.getReviewCount());
        dto.setCategoryName(product.getCategoryName());
        dto.setIsFeatured(product.getIsFeatured());
        dto.setIsOnSale(product.getIsOnSale());
        dto.setSource("fallback");
        return dto;
    }
}
