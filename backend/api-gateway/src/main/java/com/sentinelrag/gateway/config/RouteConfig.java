package com.sentinelrag.gateway.config;

import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Additional programmatic route configuration for the API Gateway.
 * <p>
 * Most routes are defined in the centralized configuration served by
 * the Config Server. This class provides a hook for any routes that
 * require programmatic logic (e.g., circuit breakers, custom predicates).
 * </p>
 */
@Configuration
public class RouteConfig {

    /**
     * Defines additional routes that complement the YAML-based route definitions.
     * Currently returns the default routes from config; extend as needed.
     *
     * @param builder the route locator builder
     * @return a configured RouteLocator
     */
    @Bean
    public RouteLocator customRoutes(RouteLocatorBuilder builder) {
        return builder.routes()
                // Health check route — always available, no auth required
                .route("health-check", r -> r
                        .path("/health")
                        .uri("forward:///actuator/health"))
                .build();
    }
}
