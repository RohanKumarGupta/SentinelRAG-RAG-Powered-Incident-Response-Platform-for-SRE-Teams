package com.sentinelrag.ingestion.kafka;

import com.sentinelrag.ingestion.dto.ChunkEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Component;

import java.util.concurrent.CompletableFuture;

/**
 * Kafka producer that publishes chunk events to the {@code document.ingested} topic.
 * Each event signals that a chunk is ready for embedding by the embedding-indexer-service.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class DocumentIngestedProducer {

    private static final String TOPIC = "document.ingested";

    private final KafkaTemplate<String, ChunkEvent> kafkaTemplate;

    /**
     * Publishes a chunk ingested event to Kafka.
     * Uses the document ID as the message key for partition affinity.
     *
     * @param event the chunk event to publish
     */
    public void publishChunkIngested(ChunkEvent event) {
        String key = event.documentId().toString();

        log.info("Publishing chunk event: chunkId={}, documentId={}, chunkIndex={}",
                event.chunkId(), event.documentId(), event.chunkIndex());

        CompletableFuture<SendResult<String, ChunkEvent>> future =
                kafkaTemplate.send(TOPIC, key, event);

        future.whenComplete((result, ex) -> {
            if (ex != null) {
                log.error("Failed to publish chunk event: chunkId={}, error={}",
                        event.chunkId(), ex.getMessage(), ex);
            } else {
                log.debug("Chunk event published successfully: chunkId={}, partition={}, offset={}",
                        event.chunkId(),
                        result.getRecordMetadata().partition(),
                        result.getRecordMetadata().offset());
            }
        });
    }
}
