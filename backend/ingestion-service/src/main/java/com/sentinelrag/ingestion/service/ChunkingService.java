package com.sentinelrag.ingestion.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.text.BreakIterator;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Service for splitting text into overlapping chunks suitable for embedding.
 * Uses sentence-boundary detection to produce natural chunk boundaries.
 */
@Slf4j
@Service
public class ChunkingService {

    /**
     * Splits text into overlapping chunks of approximately {@code maxTokens} tokens each,
     * with {@code overlap} tokens of overlap between consecutive chunks.
     * <p>
     * Uses sentence-boundary detection to avoid splitting mid-sentence when possible.
     *
     * @param text      the full text to chunk
     * @param maxTokens maximum tokens per chunk (approximately)
     * @param overlap   number of overlapping tokens between consecutive chunks
     * @return list of text chunks
     */
    public List<String> chunkText(String text, int maxTokens, int overlap) {
        if (text == null || text.isBlank()) {
            return List.of();
        }

        List<String> sentences = splitIntoSentences(text);
        List<String> chunks = new ArrayList<>();

        List<String> currentChunkSentences = new ArrayList<>();
        int currentTokenCount = 0;

        for (String sentence : sentences) {
            int sentenceTokens = estimateTokenCount(sentence);

            // If a single sentence exceeds maxTokens, split it by words
            if (sentenceTokens > maxTokens) {
                // Flush current chunk if any
                if (!currentChunkSentences.isEmpty()) {
                    chunks.add(String.join(" ", currentChunkSentences));
                    currentChunkSentences.clear();
                    currentTokenCount = 0;
                }

                List<String> subChunks = splitLongSentence(sentence, maxTokens, overlap);
                chunks.addAll(subChunks);
                continue;
            }

            if (currentTokenCount + sentenceTokens > maxTokens && !currentChunkSentences.isEmpty()) {
                // Emit current chunk
                chunks.add(String.join(" ", currentChunkSentences));

                // Build overlap: take sentences from the end of the current chunk
                List<String> overlapSentences = new ArrayList<>();
                int overlapTokenCount = 0;
                for (int i = currentChunkSentences.size() - 1; i >= 0; i--) {
                    int tokens = estimateTokenCount(currentChunkSentences.get(i));
                    if (overlapTokenCount + tokens > overlap) {
                        break;
                    }
                    overlapSentences.addFirst(currentChunkSentences.get(i));
                    overlapTokenCount += tokens;
                }

                currentChunkSentences = new ArrayList<>(overlapSentences);
                currentTokenCount = overlapTokenCount;
            }

            currentChunkSentences.add(sentence);
            currentTokenCount += sentenceTokens;
        }

        // Flush remaining
        if (!currentChunkSentences.isEmpty()) {
            chunks.add(String.join(" ", currentChunkSentences));
        }

        log.info("Chunked text into {} chunks (maxTokens={}, overlap={})", chunks.size(), maxTokens, overlap);
        return chunks;
    }

    /**
     * Estimates the token count for a text string.
     * Uses a rough heuristic: number of whitespace-delimited words multiplied by 1.3
     * to approximate subword tokenization.
     *
     * @param text the text to estimate
     * @return estimated token count
     */
    public int estimateTokenCount(String text) {
        if (text == null || text.isBlank()) {
            return 0;
        }
        String[] words = text.strip().split("\\s+");
        return (int) Math.ceil(words.length * 1.3);
    }

    /**
     * Splits text into sentences using Java's BreakIterator.
     */
    private List<String> splitIntoSentences(String text) {
        List<String> sentences = new ArrayList<>();
        BreakIterator iterator = BreakIterator.getSentenceInstance(Locale.ENGLISH);
        iterator.setText(text);

        int start = iterator.first();
        int end = iterator.next();

        while (end != BreakIterator.DONE) {
            String sentence = text.substring(start, end).strip();
            if (!sentence.isEmpty()) {
                sentences.add(sentence);
            }
            start = end;
            end = iterator.next();
        }

        return sentences;
    }

    /**
     * Splits an oversized sentence into word-based sub-chunks with overlap.
     */
    private List<String> splitLongSentence(String sentence, int maxTokens, int overlap) {
        String[] words = sentence.strip().split("\\s+");
        List<String> subChunks = new ArrayList<>();

        // Convert maxTokens back to approximate word count
        int maxWords = (int) (maxTokens / 1.3);
        int overlapWords = (int) (overlap / 1.3);

        int i = 0;
        while (i < words.length) {
            int end = Math.min(i + maxWords, words.length);
            StringBuilder sb = new StringBuilder();
            for (int j = i; j < end; j++) {
                if (j > i) sb.append(' ');
                sb.append(words[j]);
            }
            subChunks.add(sb.toString());

            if (end >= words.length) break;
            i = end - overlapWords;
        }

        return subChunks;
    }
}
