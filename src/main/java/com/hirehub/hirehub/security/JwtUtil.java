package com.hirehub.hirehub.security;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.util.Date;

@Component
public class JwtUtil {

    @Value("${jwt.secret}")
    private String SECRET;

    public SecretKey getKey() {
        return Keys.hmacShaKeyFor(SECRET.getBytes());
    }

    public String generateToken(String username, String role) {
        return Jwts.builder()
                .setSubject(username)
                .claim("role", role)
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + 1000L * 60 * 60 * 24)) // 24 hours
                .signWith(getKey(), SignatureAlgorithm.HS256)
                .compact();
    }

    public String extractUsername(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(getKey())
                .build()
                .parseClaimsJws(token)
                .getBody()
                .getSubject();
    }

    public String extractRole(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(getKey())
                .build()
                .parseClaimsJws(token)
                .getBody()
                .get("role", String.class);
    }

    public boolean validateToken(String token) {
        try {
            Jwts.parserBuilder()
                    .setSigningKey(getKey())
                    .build()
                    .parseClaimsJws(token);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Maps a role from the DB or JWT claim to a Spring Security authority (e.g. ROLE_USER).
     * Trims whitespace and strips repeated {@code ROLE_} prefixes so DB values like
     * {@code " ROLE_USER "} still match {@code hasAnyAuthority("ROLE_USER")}.
     */
    public String toGrantedAuthority(String roleInput) {
        if (roleInput == null) {
            return null;
        }
        String r = roleInput.trim();
        while (r.regionMatches(true, 0, "ROLE_", 0, "ROLE_".length())) {
            r = r.substring("ROLE_".length()).trim();
        }
        r = r.toUpperCase();
        if (r.isEmpty()) {
            return null;
        }
        // e.g. "role_user" → "ROLE_USER" (do not prefix again)
        if (r.startsWith("ROLE_")) {
            return r;
        }
        return "ROLE_" + r;
    }
}