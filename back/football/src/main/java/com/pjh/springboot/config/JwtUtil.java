package com.pjh.springboot.config;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.io.DecodingException;
import io.jsonwebtoken.security.Keys;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

/**
 * JWT utility.
 */
@Slf4j
@Component
public class JwtUtil {

    private final JwtConfig jwtConfig;
    private final SecretKey key;

    public JwtUtil(JwtConfig jwtConfig) {
        this.jwtConfig = jwtConfig;
        this.key = buildKey(jwtConfig.getSecret());
    }

    private SecretKey buildKey(String secret) {
        if (secret == null || secret.trim().isEmpty()) {
            return Keys.secretKeyFor(SignatureAlgorithm.HS256);
        }

        String normalized = secret.trim();
        if (normalized.matches("^[A-Za-z0-9+/=]+$")) {
            try {
                byte[] decoded = Decoders.BASE64.decode(normalized);
                if (decoded.length >= 32) {
                    return Keys.hmacShaKeyFor(decoded);
                }
            } catch (DecodingException | IllegalArgumentException ignored) {
                // Fall back to raw bytes.
            }
        }

        byte[] raw = normalized.getBytes(StandardCharsets.UTF_8);
        if (raw.length >= 32) {
            return Keys.hmacShaKeyFor(raw);
        }

        byte[] padded = new byte[32];
        for (int i = 0; i < padded.length; i++) {
            padded[i] = raw[i % raw.length];
        }
        return Keys.hmacShaKeyFor(padded);
    }

    /**
     * Generate a token.
     */
    public String generateToken(Long userId, String username, Integer role) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("userId", userId);
        claims.put("username", username);
        claims.put("role", role);
        return createToken(claims);
    }

    /**
     * Create a token with claims.
     */
    private String createToken(Map<String, Object> claims) {
        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + jwtConfig.getExpiration());

        return Jwts.builder()
                .setClaims(claims)
                .setSubject(claims.get("username").toString())
                .setIssuedAt(now)
                .setExpiration(expiryDate)
                .signWith(key, SignatureAlgorithm.HS256)
                .compact();
    }

    /**
     * Extract username from token.
     */
    public String getUsernameFromToken(String token) {
        return getClaimsFromToken(token).getSubject();
    }

    /**
     * Extract user id from token.
     */
    public Long getUserIdFromToken(String token) {
        try {
            Claims claims = getClaimsFromToken(token);
            return claims.get("userId", Long.class);
        } catch (JwtException e) {
            log.error("Failed to parse user id from token: {}", e.getMessage());
            return null;
        } catch (Exception e) {
            log.error("Unexpected error while parsing user id: {}", e.getMessage());
            return null;
        }
    }

    /**
     * Extract role from token.
     */
    public Integer getRoleFromToken(String token) {
        return getClaimsFromToken(token).get("role", Integer.class);
    }

    /**
     * Parse claims from token.
     */
    private Claims getClaimsFromToken(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(key)
                .build()
                .parseClaimsJws(token)
                .getBody();
    }

    /**
     * Check if token is expired.
     */
    public Boolean isTokenExpired(String token) {
        try {
            Claims claims = getClaimsFromToken(token);
            Date expiration = claims.getExpiration();
            return expiration.before(new Date());
        } catch (ExpiredJwtException e) {
            log.info("Token expired: {}", e.getMessage());
            return true;
        } catch (JwtException e) {
            log.error("Token parsing failed: {}", e.getMessage());
            return true;
        }
    }

    /**
     * Validate token.
     */
    public Boolean validateToken(String token) {
        try {
            Claims claims = getClaimsFromToken(token);
            Date expiration = claims.getExpiration();
            return !expiration.before(new Date());
        } catch (ExpiredJwtException e) {
            log.info("Token expired: {}", e.getMessage());
            return false;
        } catch (JwtException e) {
            log.error("Token validation failed: {}", e.getMessage());
            return false;
        }
    }

    /**
     * Get claims safely without throwing.
     */
    public Claims getClaimsSafe(String token) {
        try {
            return getClaimsFromToken(token);
        } catch (JwtException e) {
            String preview = token == null ? "null" : (token.length() > 12 ? token.substring(0, 12) + "..." : token);
            log.error("Failed to parse JWT token: {}", preview, e);
            return null;
        }
    }
}
