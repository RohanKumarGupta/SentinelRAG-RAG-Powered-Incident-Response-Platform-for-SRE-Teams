package com.sentinelrag.ingestion.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.UUID;

/**
 * Utility for JWT token parsing and validation.
 * In the SentinelRAG architecture, the API Gateway handles primary authentication;
 * this utility is available for optional downstream token inspection.
 */
@Slf4j
@Component
public class JwtUtil {

    private final SecretKey secretKey;

    public JwtUtil(@Value("${jwt.secret:sentinelrag-default-secret-key-change-in-production-32chars}") String secret) {
        this.secretKey = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    }

    /**
     * Extracts all claims from the given JWT token.
     *
     * @param token the JWT string
     * @return parsed claims
     */
    public Claims extractClaims(String token) {
        return Jwts.parser()
                .verifyWith(secretKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    /**
     * Extracts the subject (typically user ID) from a JWT token.
     *
     * @param token the JWT string
     * @return the subject claim
     */
    public String extractSubject(String token) {
        return extractClaims(token).getSubject();
    }

    /**
     * Extracts the team ID from the JWT token claims.
     *
     * @param token the JWT string
     * @return the team UUID, or null if not present
     */
    public UUID extractTeamId(String token) {
        String teamId = extractClaims(token).get("teamId", String.class);
        return teamId != null ? UUID.fromString(teamId) : null;
    }

    /**
     * Validates whether the token is well-formed and not expired.
     *
     * @param token the JWT string
     * @return true if valid
     */
    public boolean isValid(String token) {
        try {
            Claims claims = extractClaims(token);
            return claims.getExpiration().after(new Date());
        } catch (JwtException | IllegalArgumentException e) {
            log.debug("Invalid JWT token: {}", e.getMessage());
            return false;
        }
    }
}
