package com.ecommerce.backend.controller;

import com.ecommerce.backend.dto.ApiResponse;
import com.ecommerce.backend.service.AdminService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/admin")
@CrossOrigin(origins = {"http://localhost:3000", "http://localhost:3001"})
public class AdminController {
    
    @Autowired
    private AdminService adminService;

    @GetMapping("/dashboard/stats")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getDashboardStats() {
        try {
            Map<String, Object> stats = adminService.getDashboardStats();
            return ResponseEntity.ok(new ApiResponse<>(
                true,
                "Lấy thống kê dashboard thành công",
                stats
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new ApiResponse<>(
                false,
                e.getMessage(),
                null
            ));
        }
    }

    @GetMapping("/products/low-stock")
    public ResponseEntity<ApiResponse<java.util.List<Map<String, Object>>>> getLowStockProducts() {
        try {
            java.util.List<Map<String, Object>> products = adminService.getLowStockProducts();
            return ResponseEntity.ok(new ApiResponse<>(
                true,
                "Lấy danh sách sản phẩm sắp hết hàng thành công",
                products
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new ApiResponse<>(
                false,
                e.getMessage(),
                null
            ));
        }
    }

    @GetMapping("/sales/recent")
    public ResponseEntity<ApiResponse<java.util.List<Map<String, Object>>>> getRecentSales() {
        try {
            java.util.List<Map<String, Object>> sales = adminService.getRecentSales();
            return ResponseEntity.ok(new ApiResponse<>(
                true,
                "Lấy danh sách đơn hàng gần đây thành công",
                sales
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new ApiResponse<>(
                false,
                e.getMessage(),
                null
            ));
        }
    }
}
