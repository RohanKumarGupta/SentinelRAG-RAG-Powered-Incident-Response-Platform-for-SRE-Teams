package com.sentinelrag.embedding.kafka;

import com.sentinelrag.embedding.dto.ChunkEvent;
import com.sentinelrag.embedding.service.EmbeddingService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class DocumentIngestedConsumer {

    private static final Logger log = LoggerFactory.getLogger(DocumentIngestedConsumer.class);
    private final EmbeddingService embeddingService;

    public DocumentIngestedConsumer(EmbeddingService embeddingService) {
        this.embeddingService = embeddingService;
    }

    @KafkaListener(topics = "document.ingested", groupId = "embedding-indexer-group")
    public void consume(ChunkEvent event) {
        log.info("Received document.ingested event for chunk {}", event.chunkId());
        embeddingService.embedAndStore(event);
    }
}
