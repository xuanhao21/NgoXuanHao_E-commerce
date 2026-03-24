package com.ecommerce.backend.dto.chatbot;

/**
 * User intent types for intelligent chatbot
 */
public enum IntentType {
    BROWSE,          // User is browsing/exploring products
    RECOMMEND,       // User wants product recommendations
    COMPARE,         // User wants to compare products
    PRICE,           // User asking about pricing
    FAQ,             // General questions/FAQ
    CART,            // Questions about cart
    ORDER,           // Questions about orders
    UNKNOWN          // Cannot determine intent
}
