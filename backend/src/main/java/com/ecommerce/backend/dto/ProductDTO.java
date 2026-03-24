package com.ecommerce.backend.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProductDTO {
    private Long id;
    private String name;
    private String description;
    private BigDecimal originalPrice;
    private BigDecimal salePrice;
    private BigDecimal rating;
    private Integer reviewCount;
    private String imageUrl;
    private Integer stockQuantity;
    private String categoryName;
    private Long categoryId;
    private Boolean isFeatured;
    private Boolean isOnSale;
    private Integer purchaseCount;
}
