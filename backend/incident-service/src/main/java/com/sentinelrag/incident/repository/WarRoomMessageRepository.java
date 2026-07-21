package com.sentinelrag.incident.repository;

import com.sentinelrag.incident.entity.WarRoomMessage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

/**
 * Spring Data repository for {@link WarRoomMessage} entities.
 */
@Repository
public interface WarRoomMessageRepository extends JpaRepository<WarRoomMessage, UUID> {

    /**
     * Returns war-room messages for an incident in chronological order.
     */
    List<WarRoomMessage> findByIncidentIdOrderByCreatedAtAsc(UUID incidentId);
}
