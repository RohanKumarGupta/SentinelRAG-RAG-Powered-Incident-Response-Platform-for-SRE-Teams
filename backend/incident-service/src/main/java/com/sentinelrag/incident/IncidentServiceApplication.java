package com.sentinelrag.incident;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

/**
 * Entry point for the SentinelRAG Incident Service.
 *
 * <p>Manages the full incident lifecycle — declaration, investigation,
 * mitigation, resolution — along with real-time war-room collaboration
 * via WebSockets and an append-only timeline of events.</p>
 */
@SpringBootApplication
@EnableDiscoveryClient
public class IncidentServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(IncidentServiceApplication.class, args);
    }
}
