package com.sentinelrag.ingestion;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

/**
 * Entry point for the Ingestion Service.
 * Handles document upload, parsing, chunking, and publishing chunk events to Kafka.
 */
@SpringBootApplication
@EnableDiscoveryClient
public class IngestionServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(IngestionServiceApplication.class, args);
    }
}
