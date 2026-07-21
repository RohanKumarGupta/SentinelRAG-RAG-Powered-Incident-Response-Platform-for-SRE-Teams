package com.sentinelrag.analytics.repository;

import com.sentinelrag.analytics.entity.KnowledgeGapScore;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface KnowledgeGapScoreRepository extends JpaRepository<KnowledgeGapScore, UUID> {
    List<KnowledgeGapScore> findByTeamIdOrderByGapScoreDesc(UUID teamId);
    Optional<KnowledgeGapScore> findByTeamIdAndServiceTag(UUID teamId, String serviceTag);
}
