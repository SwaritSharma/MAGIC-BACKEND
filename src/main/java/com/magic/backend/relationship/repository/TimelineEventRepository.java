package com.magic.backend.relationship.repository;

import com.magic.backend.relationship.entity.TimelineEvent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.UUID;

@Repository
public interface TimelineEventRepository extends JpaRepository<TimelineEvent, UUID> {
    List<TimelineEvent> findByRelationshipIdOrderByEventDateDesc(UUID relationshipId);
    List<TimelineEvent> findByRelationshipIdOrderByEventDateAsc(UUID relationshipId);
}
