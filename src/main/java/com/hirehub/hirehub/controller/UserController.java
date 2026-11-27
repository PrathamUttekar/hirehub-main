package com.hirehub.hirehub.controller;

import com.hirehub.hirehub.entity.User;
import com.hirehub.hirehub.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/users")
public class UserController {

    @Autowired
    private UserService userService;

    // ✅ GET ALL USERS (Admin only — secured in SecurityConfig)
    @GetMapping
    public List<User> getAllUsers() {
        return userService.getAllUsers();
    }

    // ✅ BLOCK USER (Admin)
    @PutMapping("/{id}/block")
    public ResponseEntity<?> blockUser(@PathVariable Long id) {
        try {
            User user = userService.blockUser(id);
            return ResponseEntity.ok(Map.of(
                    "message", "User blocked successfully",
                    "userId", user.getId(),
                    "isActive", user.isActive()
            ));
        } catch (RuntimeException e) {
            return ResponseEntity.status(404).body(Map.of("message", e.getMessage()));
        }
    }

    // ✅ UNBLOCK USER (Admin)
    @PutMapping("/{id}/unblock")
    public ResponseEntity<?> unblockUser(@PathVariable Long id) {
        try {
            User user = userService.unblockUser(id);
            return ResponseEntity.ok(Map.of(
                    "message", "User unblocked successfully",
                    "userId", user.getId(),
                    "isActive", user.isActive()
            ));
        } catch (RuntimeException e) {
            return ResponseEntity.status(404).body(Map.of("message", e.getMessage()));
        }
    }

}
