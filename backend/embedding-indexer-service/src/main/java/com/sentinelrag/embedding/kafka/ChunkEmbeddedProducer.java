package com.sentinelrag.embedding.kafka;

import com.sentinelrag.embedding.dto.ChunkEmbeddedEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
public class ChunkEmbeddedProducer {

    private static final Logger log = LoggerFactory.getLogger(ChunkEmbeddedProducer.class);
    private final KafkaTemplate<String, Object> kafkaTemplate;

    public ChunkEmbeddedProducer(KafkaTemplate<String, Object> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public void publishChunkEmbedded(ChunkEmbeddedEvent event) {
        kafkaTemplate.send("chunk.embedded", event.chunkId().toString(), event);
        log.info("Published chunk.embedded event for chunk {}", event.chunkId());
    }
}
