package com.sentinelrag.embedding;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

@SpringBootApplication
@EnableDiscoveryClient
public class EmbeddingIndexerApplication {
    public static void main(String[] args) {
        SpringApplication.run(EmbeddingIndexerApplication.class, args);
    }
}
