package com.ecommerce.backend.controller;

import com.ecommerce.backend.dto.ApiResponse;
import com.ecommerce.backend.dto.UserDTO;
import com.ecommerce.backend.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/admin/users")
@CrossOrigin(origins = {"http://localhost:3000", "http://localhost:3001"})
public class AdminUserController {
    
    @Autowired
    private UserService userService;

    @GetMapping
    public ResponseEntity<ApiResponse<List<UserDTO>>> getAllUsers() {
        try {
            List<UserDTO> users = userService.getAllUsers();
            return ResponseEntity.ok(new ApiResponse<>(
                true,
                "Lấy danh sách người dùng thành công",
                users
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new ApiResponse<>(
                false,
                e.getMessage(),
                null
            ));
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteUser(@PathVariable Long id) {
        try {
            userService.deleteUser(id);
            return ResponseEntity.ok(new ApiResponse<>(
                true,
                "Xóa người dùng thành công",
                null
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new ApiResponse<>(
                false,
                e.getMessage(),
                null
            ));
        }
    }

    @PatchMapping("/{id}/role")
    public ResponseEntity<ApiResponse<UserDTO>> updateUserRole(
            @PathVariable Long id,
            @RequestParam String role) {
        try {
            UserDTO updated = userService.updateUserRole(id, role);
            return ResponseEntity.ok(new ApiResponse<>(
                true,
                "Cập nhật role thành công",
                updated
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new ApiResponse<>(
                false,
                e.getMessage(),
                null
            ));
        }
    }

    @PatchMapping("/{id}/ban")
    public ResponseEntity<ApiResponse<UserDTO>> banUser(
            @PathVariable Long id,
            @RequestBody java.util.Map<String, Boolean> request) {
        try {
            Boolean banned = request.get("banned");
            UserDTO updated = userService.updateUserBanStatus(id, banned);
            return ResponseEntity.ok(new ApiResponse<>(
                true,
                banned ? "User đã bị ban" : "User đã được bỏ ban",
                updated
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
