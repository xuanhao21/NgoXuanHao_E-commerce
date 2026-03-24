package com.ecommerce.backend.service;

import com.ecommerce.backend.dto.UserInteractionDTO;
import com.ecommerce.backend.entity.Product;
import com.ecommerce.backend.entity.User;
import com.ecommerce.backend.entity.UserInteraction;
import com.ecommerce.backend.repository.ProductRepository;
import com.ecommerce.backend.repository.UserInteractionRepository;
import com.ecommerce.backend.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class UserInteractionService {
    
    private static final Logger logger = LoggerFactory.getLogger(UserInteractionService.class);
    
    private final UserInteractionRepository interactionRepository;
    private final UserRepository userRepository;
    private final ProductRepository productRepository;
    
    public UserInteractionService(UserInteractionRepository interactionRepository,
                                 UserRepository userRepository,
                                 ProductRepository productRepository) {
        this.interactionRepository = interactionRepository;
        this.userRepository = userRepository;
        this.productRepository = productRepository;
    }
    
    @Transactional
    public UserInteractionDTO trackInteraction(Long userId, Long productId, String interactionType) {
        try {
            User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found: " + userId));
            
            Product product = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Product not found: " + productId));
            
            UserInteraction interaction = new UserInteraction();
            interaction.setUser(user);
            interaction.setProduct(product);
            interaction.setInteractionType(UserInteraction.InteractionType.valueOf(interactionType.toUpperCase()));
            
            UserInteraction saved = interactionRepository.save(interaction);
            
            logger.info("Tracked {} interaction for user {} on product {}", 
                interactionType, userId, productId);
            
            return UserInteractionDTO.fromEntity(saved);
            
        } catch (Exception e) {
            logger.error("Error tracking interaction: ", e);
            throw new RuntimeException("Failed to track interaction: " + e.getMessage());
        }
    }
    
    public List<UserInteractionDTO> getUserInteractions(Long userId) {
        List<UserInteraction> interactions = interactionRepository.findByUserIdOrderByCreatedAtDesc(userId);
        return interactions.stream()
            .map(UserInteractionDTO::fromEntity)
            .collect(Collectors.toList());
    }
    
    public List<UserInteractionDTO> getRecentUserInteractions(Long userId, int days) {
        LocalDateTime since = LocalDateTime.now().minusDays(days);
        List<UserInteraction> interactions = interactionRepository.findRecentInteractionsByUser(userId, since);
        return interactions.stream()
            .map(UserInteractionDTO::fromEntity)
            .collect(Collectors.toList());
    }
    
    public List<UserInteractionDTO> getProductInteractions(Long productId) {
        List<UserInteraction> interactions = interactionRepository.findByProductIdOrderByCreatedAtDesc(productId);
        return interactions.stream()
            .map(UserInteractionDTO::fromEntity)
            .collect(Collectors.toList());
    }
    
    public Long getProductInteractionCount(Long productId, String interactionType) {
        UserInteraction.InteractionType type = UserInteraction.InteractionType.valueOf(interactionType.toUpperCase());
        return interactionRepository.countByProductAndType(productId, type);
    }
}
