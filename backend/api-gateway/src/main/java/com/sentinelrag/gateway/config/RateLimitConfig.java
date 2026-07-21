package com.sentinelrag.gateway.config;

import org.springframework.cloud.gateway.filter.ratelimit.KeyResolver;
import org.springframework.cloud.gateway.filter.ratelimit.RedisRateLimiter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import reactor.core.publisher.Mono;

/**
 * Redis-based rate limiting configuration for the API Gateway.
 * <p>
 * Limits request rates per user (identified by X-User-Id header injected
 * by the JWT filter) to protect downstream services from abuse.
 * Falls back to client IP for unauthenticated requests.
 * </p>
 */
@Configuration
public class RateLimitConfig {

    /**
     * Configures a Redis-backed rate limiter.
     * <ul>
     *   <li><b>replenishRate</b>: 10 requests per second steady state</li>
     *   <li><b>burstCapacity</b>: 20 requests allowed in a burst</li>
     *   <li><b>requestedTokens</b>: 1 token consumed per request</li>
     * </ul>
     *
     * @return a configured RedisRateLimiter
     */
    @Bean
    public RedisRateLimiter redisRateLimiter() {
        return new RedisRateLimiter(10, 20, 1);
    }

    /**
     * Resolves the rate-limiting key from the authenticated user's ID.
     * <p>
     * After JWT validation, the gateway injects X-User-Id into the request.
     * This resolver uses that header as the rate-limit key, ensuring per-user
     * throttling. If no user ID is present (public endpoints), the client IP is used.
     * </p>
     *
     * @return a KeyResolver for per-user rate limiting
     */
    @Bean
    public KeyResolver userKeyResolver() {
        return exchange -> {
            String userId = exchange.getRequest().getHeaders().getFirst("X-User-Id");
            if (userId != null && !userId.isBlank()) {
                return Mono.just(userId);
            }
            // Fallback to client IP for unauthenticated requests
            String ip = exchange.getRequest().getRemoteAddress() != null
                    ? exchange.getRequest().getRemoteAddress().getAddress().getHostAddress()
                    : "anonymous";
            return Mono.just(ip);
        };
    }
}
