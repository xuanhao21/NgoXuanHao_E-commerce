package com.ecommerce.backend.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class HybridRecommendationDTO {
    private Long productId;
    private String productName;
    private String imageUrl;
    private Double salePrice;
    private Double originalPrice;
    private Double rating;
    private Integer reviewCount;
    private String categoryName;
    private Boolean isFeatured;
    private Boolean isOnSale;
    
    private Double mlScore;
    private String source;
    private Double cfScore;
    private Double contentScore;
    private Double popularityScore;
}
