package com.ecommerce.backend.dto.chatbot;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

/**
 * User context for personalized chatbot responses
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserContext {
    private Long userId;
    private String userName;
    
    // Purchase history
    private Integer totalOrders;
    private Double totalSpent;
    private List<String> recentPurchases; // Product names
    
    // Preferences
    private List<String> favoriteCategories;
    private String preferredPriceRange;
    
    // Current session
    private List<String> currentCartItems;
    private Integer cartItemCount;
    private Double cartTotal;
    
    // Interaction history
    private List<String> recentlyViewedProducts;
    private Map<String, Integer> categoryInteractionCount;
    
    // ML insights
    private List<Long> mlRecommendedProductIds;
    private String userSegment; // e.g., "high_value", "frequent_buyer", "new_user"
}
