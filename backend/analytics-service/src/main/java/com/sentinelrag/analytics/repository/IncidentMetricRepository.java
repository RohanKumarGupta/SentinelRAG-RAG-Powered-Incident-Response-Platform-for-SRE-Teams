package com.sentinelrag.analytics.repository;

import com.sentinelrag.analytics.entity.IncidentMetric;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface IncidentMetricRepository extends JpaRepository<IncidentMetric, UUID> {
    List<IncidentMetric> findByTeamId(UUID teamId);
    Optional<IncidentMetric> findByIncidentId(UUID incidentId);

    @Query("SELECT AVG(m.timeToResolveMinutes) FROM IncidentMetric m WHERE m.teamId = :teamId AND m.timeToResolveMinutes IS NOT NULL")
    Double findAverageTtrByTeamId(UUID teamId);

    @Query("SELECT m.serviceTag, AVG(m.timeToResolveMinutes), COUNT(m) FROM IncidentMetric m WHERE m.teamId = :teamId AND m.timeToResolveMinutes IS NOT NULL GROUP BY m.serviceTag")
    List<Object[]> findAverageTtrByServiceTag(UUID teamId);

    @Query("SELECT DISTINCT m.teamId FROM IncidentMetric m")
    List<UUID> findDistinctTeamIds();

    @Query("SELECT m.serviceTag, COUNT(m) FROM IncidentMetric m WHERE m.teamId = :teamId GROUP BY m.serviceTag")
    List<Object[]> countByServiceTag(UUID teamId);
}
