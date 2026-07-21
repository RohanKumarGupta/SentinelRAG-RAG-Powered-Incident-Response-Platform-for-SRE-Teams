package com.sentinelrag.postmortem.repository;

import com.sentinelrag.postmortem.entity.Postmortem;
import com.sentinelrag.postmortem.entity.PostmortemStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface PostmortemRepository extends JpaRepository<Postmortem, UUID> {
    Optional<Postmortem> findByIncidentId(UUID incidentId);
    List<Postmortem> findByTeamIdOrderByCreatedAtDesc(UUID teamId);
    List<Postmortem> findByStatus(PostmortemStatus status);
}
