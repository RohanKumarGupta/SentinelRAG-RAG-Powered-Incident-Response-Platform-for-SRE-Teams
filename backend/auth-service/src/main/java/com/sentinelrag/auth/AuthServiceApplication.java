package com.sentinelrag.auth;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

/**
 * Authentication and Authorization Service for SentinelRAG.
 * <p>
 * Handles user registration, login, JWT token issuance and refresh,
 * and team management. Issues access and refresh tokens consumed
 * by the API Gateway for downstream service authentication.
 * </p>
 */
@SpringBootApplication
@EnableDiscoveryClient
public class AuthServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(AuthServiceApplication.class, args);
    }
}
