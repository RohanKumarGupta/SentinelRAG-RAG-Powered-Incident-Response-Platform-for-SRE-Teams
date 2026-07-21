package com.sentinelrag.gateway.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.reactive.CorsWebFilter;
import org.springframework.web.cors.reactive.UrlBasedCorsConfigurationSource;

import java.util.List;

/**
 * Security configuration for the API Gateway.
 * <p>
 * Since the gateway handles JWT authentication itself via {@link com.sentinelrag.gateway.filter.JwtAuthFilter},
 * Spring Security auto-configuration is not used. This class provides explicit CORS
 * configuration as a reactive web filter.
 * </p>
 */
@Configuration
public class SecurityConfig {

    /**
     * Configures a CORS web filter for reactive (WebFlux) gateway requests.
     * <p>
     * Allows cross-origin requests from the frontend (localhost:5173 by default)
     * with credentials, all methods, and all headers.
     * </p>
     *
     * @return a CorsWebFilter with permissive development defaults
     */
    @Bean
    public CorsWebFilter corsWebFilter() {
        CorsConfiguration corsConfig = new CorsConfiguration();
        corsConfig.setAllowedOriginPatterns(List.of("http://localhost:5173", "http://localhost:*"));
        corsConfig.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        corsConfig.setAllowedHeaders(List.of("*"));
        corsConfig.setAllowCredentials(true);
        corsConfig.setMaxAge(3600L);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", corsConfig);

        return new CorsWebFilter(source);
    }
}
