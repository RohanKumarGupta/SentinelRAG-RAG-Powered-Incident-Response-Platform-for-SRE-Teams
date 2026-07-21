package com.sentinelrag.ingestion.service;

import lombok.extern.slf4j.Slf4j;
import org.apache.tika.Tika;
import org.apache.tika.exception.TikaException;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;

/**
 * Service for extracting text content from uploaded documents.
 * Leverages Apache Tika to support PDF, DOCX, Markdown, plain text, and more.
 */
@Slf4j
@Service
public class DocumentParserService {

    private final Tika tika;

    public DocumentParserService() {
        this.tika = new Tika();
        // Set a generous max string length for large documents (10 MB of text)
        this.tika.setMaxStringLength(10 * 1024 * 1024);
    }

    /**
     * Extracts plain text from the uploaded file using Apache Tika.
     * Supports PDF, DOCX, MD, TXT, HTML, and many other formats.
     *
     * @param file the uploaded multipart file
     * @return extracted text content
     * @throws IllegalArgumentException if the file is null or empty
     * @throws RuntimeException         if text extraction fails
     */
    public String extractText(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("File must not be null or empty");
        }

        String filename = file.getOriginalFilename();
        log.info("Parsing document: filename={}, contentType={}, size={}",
                filename, file.getContentType(), file.getSize());

        try (InputStream inputStream = file.getInputStream()) {
            String text = tika.parseToString(inputStream);

            if (text == null || text.isBlank()) {
                log.warn("No text content extracted from file: {}", filename);
                throw new RuntimeException("No text content could be extracted from file: " + filename);
            }

            log.info("Successfully extracted {} characters from: {}", text.length(), filename);
            return text.strip();

        } catch (TikaException e) {
            log.error("Tika parsing error for file '{}': {}", filename, e.getMessage(), e);
            throw new RuntimeException("Failed to parse document: " + e.getMessage(), e);
        } catch (IOException e) {
            log.error("IO error reading file '{}': {}", filename, e.getMessage(), e);
            throw new RuntimeException("Failed to read document file: " + e.getMessage(), e);
        }
    }

    /**
     * Returns raw text content as-is. Useful for direct text ingestion without file upload.
     *
     * @param rawText the raw text content
     * @return the text content, trimmed
     * @throws IllegalArgumentException if rawText is null or blank
     */
    public String extractText(String rawText) {
        if (rawText == null || rawText.isBlank()) {
            throw new IllegalArgumentException("Raw text must not be null or blank");
        }
        return rawText.strip();
    }
}
