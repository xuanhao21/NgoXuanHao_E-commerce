package com.ecommerce.backend.service;

import com.ecommerce.backend.dto.ProductDTO;
import com.ecommerce.backend.entity.Product;
import com.ecommerce.backend.entity.ProductSimilarity;
import com.ecommerce.backend.repository.ProductRepository;
import com.ecommerce.backend.repository.ProductSimilarityRepository;
import com.ecommerce.backend.repository.UserInteractionRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class RecommendationService {

    private static final Logger logger = LoggerFactory.getLogger(RecommendationService.class);

    private final ProductRepository productRepository;
    private final ProductSimilarityRepository similarityRepository;
    private final UserInteractionRepository interactionRepository;
    private final ProductService productService;
    private final WebClient webClient;

    @Value("${ml.service.url:http://localhost:5000}")
    private String mlServiceUrl;

    @Value("${ml.service.enabled:false}")
    private boolean mlServiceEnabled;

    public RecommendationService(ProductRepository productRepository,
            ProductSimilarityRepository similarityRepository,
            UserInteractionRepository interactionRepository,
            ProductService productService,
            WebClient.Builder webClientBuilder) {
        this.productRepository = productRepository;
        this.similarityRepository = similarityRepository;
        this.interactionRepository = interactionRepository;
        this.productService = productService;
        this.webClient = webClientBuilder.build();
    }

    public List<ProductDTO> getRecommendationsForUser(Long userId, int limit) {
        if (mlServiceEnabled) {
            try {
                return getMLRecommendations(userId, limit);
            } catch (Exception e) {
                logger.warn("ML service unavailable, falling back to rule-based recommendations", e);
            }
        }

        return getRuleBasedRecommendations(userId, limit);
    }

    public List<ProductDTO> getSimilarProducts(Long productId, int limit) {
        List<ProductSimilarity> similarities = similarityRepository.findSimilarProducts(productId);

        if (!similarities.isEmpty()) {
            return similarities.stream()
                    .limit(limit)
                    .map(sim -> {
                        try {
                            return productService.getProductById(sim.getSimilarProduct().getId());
                        } catch (Exception e) {
                            return null;
                        }
                    })
                    .filter(dto -> dto != null)
                    .collect(Collectors.toList());
        }

        return getSimilarProductsFallback(productId, limit);
    }

    private List<ProductDTO> getMLRecommendations(Long userId, int limit) {
        try {
            String url = mlServiceUrl + "/api/ml/recommend/user/" + userId + "?limit=" + limit;

            List<Long> productIds = webClient.get()
                    .uri(url)
                    .retrieve()
                    .bodyToFlux(Long.class)
                    .collectList()
                    .block();

            if (productIds != null && !productIds.isEmpty()) {
                return productIds.stream()
                        .map(id -> {
                            try {
                                return productService.getProductById(id);
                            } catch (Exception e) {
                                return null;
                            }
                        })
                        .filter(dto -> dto != null)
                        .collect(Collectors.toList());
            }

        } catch (Exception e) {
            logger.error("Error calling ML service: ", e);
        }

        return new ArrayList<>();
    }

    private List<ProductDTO> getRuleBasedRecommendations(Long userId, int limit) {
        List<ProductDTO> recommendations = new ArrayList<>();

        try {
            List<Product> trendingProducts = productRepository.findAll().stream()
                    .sorted((p1, p2) -> {
                        int score1 = calculateTrendingScore(p1);
                        int score2 = calculateTrendingScore(p2);
                        return Integer.compare(score2, score1);
                    })
                    .limit(limit)
                    .collect(Collectors.toList());

            recommendations = trendingProducts.stream()
                    .map(this::convertToDTO)
                    .collect(Collectors.toList());

        } catch (Exception e) {
            logger.error("Error getting rule-based recommendations: ", e);
        }

        if (recommendations.isEmpty()) {
            try {
                recommendations = productService.getFeaturedProducts();
                if (recommendations.size() > limit) {
                    recommendations = recommendations.subList(0, limit);
                }
            } catch (Exception e) {
                logger.error("Error getting featured products fallback: ", e);
            }
        }

        return recommendations;
    }

    private List<ProductDTO> getSimilarProductsFallback(Long productId, int limit) {
        try {
            Product product = productRepository.findById(productId)
                    .orElseThrow(() -> new RuntimeException("Product not found"));

            List<Product> similarProducts = productRepository.findByCategoryId(product.getCategory().getId());

            return similarProducts.stream()
                    .filter(p -> !p.getId().equals(productId))
                    .limit(limit)
                    .map(this::convertToDTO)
                    .collect(Collectors.toList());

        } catch (Exception e) {
            logger.error("Error getting similar products fallback: ", e);
            return new ArrayList<>();
        }
    }

    public List<ProductDTO> getTrendingProducts(int limit) {
        // Try ML service first for trending/popular products
        if (mlServiceEnabled) {
            try {
                logger.info("Fetching trending products from ML service");
                List<Long> trendingIds = webClient.get()
                        .uri(mlServiceUrl + "/api/ml/trending?limit=" + limit)
                        .retrieve()
                        .bodyToFlux(Long.class)
                        .collectList()
                        .block();

                if (trendingIds != null && !trendingIds.isEmpty()) {
                    return trendingIds.stream()
                            .map(id -> {
                                try {
                                    return productService.getProductById(id);
                                } catch (Exception e) {
                                    return null;
                                }
                            })
                            .filter(dto -> dto != null)
                            .collect(Collectors.toList());
                }
            } catch (Exception e) {
                logger.warn("ML trending service unavailable, using rule-based trending", e);
            }
        }

        // Fallback: Rule-based trending with enhanced ML-like scoring
        List<Product> products = productRepository.findAll();

        return products.stream()
                .sorted((p1, p2) -> {
                    int score1 = calculateTrendingScore(p1);
                    int score2 = calculateTrendingScore(p2);
                    return Integer.compare(score2, score1);
                })
                .limit(limit)
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    private int calculateTrendingScore(Product product) {
        int score = 0;

        // Purchase count is the most important factor (weighted heavily)
        if (product.getPurchaseCount() != null) {
            score += product.getPurchaseCount() * 10; // Increased weight
        }

        // Rating contributes to popularity
        if (product.getRating() != null) {
            score += product.getRating().multiply(BigDecimal.valueOf(15)).intValue(); // Increased weight
        }

        // Review count indicates engagement
        if (product.getReviewCount() != null) {
            score += product.getReviewCount() * 2; // Increased weight
        }

        // Featured products get a boost
        if (product.getIsFeatured() != null && product.getIsFeatured()) {
            score += 30; // Increased weight
        }

        // Sale products are more attractive
        if (product.getIsOnSale() != null && product.getIsOnSale()) {
            score += 15; // Increased weight
        }

        return score;
    }

    private ProductDTO convertToDTO(Product product) {
        ProductDTO dto = new ProductDTO();
        dto.setId(product.getId());
        dto.setName(product.getName());
        dto.setDescription(product.getDescription());
        dto.setOriginalPrice(product.getOriginalPrice());
        dto.setSalePrice(product.getSalePrice());
        dto.setRating(product.getRating());
        dto.setReviewCount(product.getReviewCount());
        dto.setImageUrl(product.getImageUrl());
        dto.setStockQuantity(product.getStockQuantity());
        dto.setCategoryId(product.getCategory() != null ? product.getCategory().getId() : null);
        dto.setCategoryName(product.getCategory() != null ? product.getCategory().getName() : null);
        dto.setIsFeatured(product.getIsFeatured());
        dto.setIsOnSale(product.getIsOnSale());
        return dto;
    }
}
