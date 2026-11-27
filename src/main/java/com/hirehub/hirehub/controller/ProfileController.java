package com.hirehub.hirehub.controller;

import com.hirehub.hirehub.entity.User;
import com.hirehub.hirehub.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * ProfileController — /api/profile/**
 *
 * Handles reading and updating user profile data with IDOR protection.
 */
@RestController
@RequestMapping("/api/profile")
public class ProfileController {

    @Autowired
    private UserService userService;

    // ── GET /api/profile/me ────────────────────────────────────────────
    @PreAuthorize("isAuthenticated()")
    @GetMapping("/me")
    public ResponseEntity<?> getMyProfile(Authentication auth) {
        User currentUser = userService.getUserByEmail(auth.getName());
        if (currentUser == null) {
            return ResponseEntity.status(404).body(Map.of("message", "User not found"));
        }
        return getProfile(currentUser.getId(), auth);
    }

    // ── PUT /api/profile/me ────────────────────────────────────────────
    @PreAuthorize("isAuthenticated()")
    @PutMapping("/me")
    public ResponseEntity<?> updateMyProfile(@RequestBody Map<String, String> body, Authentication auth) {
        User currentUser = userService.getUserByEmail(auth.getName());
        if (currentUser == null) {
            return ResponseEntity.status(404).body(Map.of("message", "User not found"));
        }
        return updateProfile(currentUser.getId(), body, auth);
    }

    // ── GET /api/profile/{userId} ──────────────────────────────────────
    @PreAuthorize("isAuthenticated()")
    @GetMapping("/{userId}")
    public ResponseEntity<?> getProfile(@PathVariable Long userId, Authentication auth) {
        try {
            User u = userService.getUserById(userId);

            Map<String, Object> data = new LinkedHashMap<>();
            data.put("id",             u.getId());
            data.put("name",           nvl(u.getName()));
            data.put("email",          nvl(u.getEmail()));
            data.put("phone",          nvl(u.getPhone()));
            data.put("headline",       nvl(u.getHeadline()));
            data.put("skills",         nvl(u.getSkills()));
            data.put("degree",         nvl(u.getDegree()));
            data.put("college",        nvl(u.getCollege()));
            data.put("experience",     nvl(u.getExperience()));
            data.put("expectedSalary", nvl(u.getExpectedSalary()));
            data.put("companyName",    nvl(u.getCompanyName()));
            data.put("designation",    nvl(u.getDesignation()));
            data.put("industry",       nvl(u.getIndustry()));
            data.put("companySize",    nvl(u.getCompanySize()));
            data.put("companyWebsite", nvl(u.getCompanyWebsite()));

            return ResponseEntity.ok(data);
        } catch (RuntimeException e) {
            return ResponseEntity.status(404).body(Map.of("message", e.getMessage()));
        }
    }

    // ── PUT /api/profile/{userId} ──────────────────────────────────────
    // 🛡️ IDOR Defense: Users can ONLY update their own profile (Admins can update any)
    @PreAuthorize("isAuthenticated()")
    @PutMapping("/{userId}")
    public ResponseEntity<?> updateProfile(@PathVariable Long userId,
                                           @RequestBody Map<String, String> body,
                                           Authentication auth) {
        if (auth != null) {
            User currentUser = userService.getUserByEmail(auth.getName());
            boolean isAdmin = auth.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));

            if (!isAdmin && currentUser != null && !currentUser.getId().equals(userId)) {
                throw new SecurityException("Access denied: You can only edit your own profile.");
            }
        }

        try {
            User u = userService.updateProfile(userId, body);
            return ResponseEntity.ok(Map.of(
                    "message", "Profile updated successfully",
                    "userId",  u.getId()
            ));
        } catch (RuntimeException e) {
            return ResponseEntity.status(400).body(Map.of("message", e.getMessage()));
        }
    }

    private String nvl(String v) { return v != null ? v : ""; }
}
