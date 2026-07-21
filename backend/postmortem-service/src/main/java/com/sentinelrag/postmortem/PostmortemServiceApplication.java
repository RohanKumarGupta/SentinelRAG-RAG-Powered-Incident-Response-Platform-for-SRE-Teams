package com.sentinelrag.postmortem;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

@SpringBootApplication
@EnableDiscoveryClient
public class PostmortemServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(PostmortemServiceApplication.class, args);
    }
}
