package com.ecommerce.backend.service;

import com.ecommerce.backend.repository.OrderRepository;
import com.ecommerce.backend.repository.ProductRepository;
import com.ecommerce.backend.repository.UserRepository;
import com.ecommerce.backend.entity.Order;
import com.ecommerce.backend.entity.Product;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class AdminService {
    
    @Autowired
    private ProductRepository productRepository;
    
    @Autowired
    private OrderRepository orderRepository;
    
    @Autowired
    private UserRepository userRepository;

    public Map<String, Object> getDashboardStats() {
        Map<String, Object> stats = new HashMap<>();
        
        // Total products
        long totalProducts = productRepository.count();
        stats.put("totalProducts", totalProducts);
        
        // Total orders
        long totalOrders = orderRepository.count();
        stats.put("totalOrders", totalOrders);
        
        // Total users
        long totalUsers = userRepository.count();
        stats.put("totalUsers", totalUsers);
        
        // Total revenue
        List<Order> allOrders = orderRepository.findAll();
        BigDecimal totalRevenue = allOrders.stream()
            .map(Order::getTotalAmount)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        stats.put("totalRevenue", totalRevenue);
        
        // Low stock count (products with stock < 20)
        long lowStockCount = productRepository.findAll().stream()
            .filter(p -> p.getStockQuantity() < 20)
            .count();
        stats.put("lowStockCount", lowStockCount);
        
        // Recent orders count (last 7 days)
        LocalDateTime sevenDaysAgo = LocalDateTime.now().minusDays(7);
        long recentOrdersCount = allOrders.stream()
            .filter(o -> o.getCreatedAt().isAfter(sevenDaysAgo))
            .count();
        stats.put("recentOrdersCount", recentOrdersCount);
        
        return stats;
    }

    public List<Map<String, Object>> getLowStockProducts() {
        return productRepository.findAll().stream()
            .filter(p -> p.getStockQuantity() < 20)
            .sorted(Comparator.comparingInt(Product::getStockQuantity))
            .limit(10)
            .map(product -> {
                Map<String, Object> map = new HashMap<>();
                map.put("id", product.getId());
                map.put("name", product.getName());
                map.put("stockQuantity", product.getStockQuantity());
                map.put("categoryName", product.getCategory().getName());
                map.put("salePrice", product.getSalePrice());
                return map;
            })
            .collect(Collectors.toList());
    }

    public List<Map<String, Object>> getRecentSales() {
        return orderRepository.findAll().stream()
            .sorted(Comparator.comparing(Order::getCreatedAt).reversed())
            .limit(10)
            .map(order -> {
                Map<String, Object> map = new HashMap<>();
                map.put("id", order.getId());
                map.put("orderNumber", order.getOrderNumber());
                map.put("userName", order.getUser().getName());
                map.put("totalAmount", order.getTotalAmount());
                map.put("status", order.getStatus());
                map.put("createdAt", order.getCreatedAt());
                return map;
            })
            .collect(Collectors.toList());
    }
}
