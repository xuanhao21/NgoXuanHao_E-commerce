package com.ecommerce.backend.controller;

import com.ecommerce.backend.dto.ApiResponse;
import com.ecommerce.backend.dto.WishlistDTO;
import com.ecommerce.backend.service.WishlistService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/wishlist")
@CrossOrigin(origins = {"http://localhost:3000", "http://localhost:3001"})
public class WishlistController {
    
    @Autowired
    private WishlistService wishlistService;

    @GetMapping("/user/{userId}")
    public ResponseEntity<ApiResponse<List<WishlistDTO>>> getWishlistByUserId(@PathVariable Long userId) {
        try {
            List<WishlistDTO> wishlist = wishlistService.getWishlistByUserId(userId);
            return ResponseEntity.ok(new ApiResponse<>(
                true,
                "Lấy danh sách yêu thích thành công",
                wishlist
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new ApiResponse<>(
                false,
                e.getMessage(),
                null
            ));
        }
    }

    @PostMapping("/user/{userId}/product/{productId}")
    public ResponseEntity<ApiResponse<WishlistDTO>> addToWishlist(
            @PathVariable Long userId,
            @PathVariable Long productId) {
        try {
            WishlistDTO wishlist = wishlistService.addToWishlist(userId, productId);
            return ResponseEntity.ok(new ApiResponse<>(
                true,
                "Thêm vào danh sách yêu thích thành công",
                wishlist
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new ApiResponse<>(
                false,
                e.getMessage(),
                null
            ));
        }
    }

    @DeleteMapping("/user/{userId}/product/{productId}")
    public ResponseEntity<ApiResponse<Void>> removeFromWishlist(
            @PathVariable Long userId,
            @PathVariable Long productId) {
        try {
            System.out.println("DELETE wishlist request - userId: " + userId + ", productId: " + productId);
            wishlistService.removeFromWishlist(userId, productId);
            System.out.println("DELETE wishlist success");
            return ResponseEntity.ok(new ApiResponse<>(
                true,
                "Xóa khỏi danh sách yêu thích thành công",
                null
            ));
        } catch (Exception e) {
            System.err.println("DELETE wishlist error: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.ok(new ApiResponse<>(
                false,
                e.getMessage(),
                null
            ));
        }
    }

    @GetMapping("/user/{userId}/count")
    public ResponseEntity<ApiResponse<Long>> countWishlistByUserId(@PathVariable Long userId) {
        try {
            long count = wishlistService.countWishlistByUserId(userId);
            return ResponseEntity.ok(new ApiResponse<>(
                true,
                "Đếm số sản phẩm yêu thích thành công",
                count
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new ApiResponse<>(
                false,
                e.getMessage(),
                null
            ));
        }
    }

    @GetMapping("/user/{userId}/product/{productId}/check")
    public ResponseEntity<ApiResponse<Boolean>> checkInWishlist(
            @PathVariable Long userId,
            @PathVariable Long productId) {
        try {
            boolean isInWishlist = wishlistService.isInWishlist(userId, productId);
            return ResponseEntity.ok(new ApiResponse<>(
                true,
                "Kiểm tra thành công",
                isInWishlist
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
