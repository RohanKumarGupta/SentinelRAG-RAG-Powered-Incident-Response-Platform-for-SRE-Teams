package com.sentinelrag.incident.repository;

import com.sentinelrag.incident.entity.Incident;
import com.sentinelrag.incident.entity.IncidentStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

/**
 * Spring Data repository for {@link Incident} entities.
 */
@Repository
public interface IncidentRepository extends JpaRepository<Incident, UUID> {

    /**
     * Lists all incidents for a team, newest first.
     */
    List<Incident> findByTeamIdOrderByDeclaredAtDesc(UUID teamId);

    /**
     * Lists all incidents with a given status, newest first.
     */
    List<Incident> findByStatusOrderByDeclaredAtDesc(IncidentStatus status);

    /**
     * Lists incidents for a team filtered by status, newest first.
     */
    List<Incident> findByTeamIdAndStatusOrderByDeclaredAtDesc(UUID teamId, IncidentStatus status);
}
