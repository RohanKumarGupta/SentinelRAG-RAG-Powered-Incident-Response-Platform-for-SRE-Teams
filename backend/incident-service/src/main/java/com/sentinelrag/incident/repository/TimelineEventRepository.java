package com.sentinelrag.incident.repository;

import com.sentinelrag.incident.entity.TimelineEvent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

/**
 * Spring Data repository for {@link TimelineEvent} entities.
 */
@Repository
public interface TimelineEventRepository extends JpaRepository<TimelineEvent, UUID> {

    /**
     * Returns timeline events for an incident in chronological order.
     */
    List<TimelineEvent> findByIncidentIdOrderByCreatedAtAsc(UUID incidentId);
}
