package com.sentinelrag.ingestion.repository;

import com.sentinelrag.ingestion.entity.SourceDocument;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

/**
 * Repository for {@link SourceDocument} persistence operations.
 */
@Repository
public interface SourceDocumentRepository extends JpaRepository<SourceDocument, UUID> {

    /**
     * Finds all documents belonging to a team, ordered by creation date descending.
     *
     * @param teamId the team identifier
     * @return list of documents sorted newest first
     */
    List<SourceDocument> findByTeamIdOrderByCreatedAtDesc(UUID teamId);

    /**
     * Counts total documents for a given team.
     *
     * @param teamId the team identifier
     * @return document count
     */
    long countByTeamId(UUID teamId);
}
