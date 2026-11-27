package com.hirehub.hirehub.controller;

import com.hirehub.hirehub.dto.LoginRequest;
import com.hirehub.hirehub.dto.RegisterRequest;
import com.hirehub.hirehub.entity.User;
import com.hirehub.hirehub.security.JwtUtil;
import com.hirehub.hirehub.service.UserService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api")
public class AuthController {
    @Autowired
    private UserService userService;

    @Autowired
    private JwtUtil jwtUtil;

    // LOGIN API — returns JSON {token, role, userId}
    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequest request) {
        try {
            User user = userService.login(
                    request.getEmailOrPhone(),
                    request.getPassword()
            );

            if (user.getRoles() == null || user.getRoles().isEmpty()) {
                return ResponseEntity.status(500)
                        .body(Map.of("message", "Account has no role assigned; contact support."));
            }

            String rawRole = user.getRoles().iterator().next().getRoleName();
            String authority = jwtUtil.toGrantedAuthority(rawRole);
            if (authority == null) {
                return ResponseEntity.status(500)
                        .body(Map.of("message", "Account has no valid role; contact support."));
            }
            // JWT claim + API response use short names (USER, RECRUITER, ADMIN)
            String roleShort = authority.substring("ROLE_".length());
            String token = jwtUtil.generateToken(user.getEmail(), roleShort);

            return ResponseEntity.ok(Map.of(
                    "token", token,
                    "role", roleShort,
                    "userId", user.getId(),
                    "name", user.getName()
            ));
        } catch (RuntimeException e) {
            return ResponseEntity.status(401).body(Map.of("message", e.getMessage()));
        }
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(@Valid @RequestBody RegisterRequest request) {
        try {
            User user = userService.register(request);
            return ResponseEntity.ok(Map.of("message", "Registered successfully", "userId", user.getId()));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }
}
