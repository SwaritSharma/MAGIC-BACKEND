package com.magic.backend.tuffy.engine;

import com.magic.backend.relationship.entity.TimelineEvent;
import com.magic.backend.relationship.repository.TimelineEventRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class RelationshipKnowledgeService {

    private final TimelineEventRepository timelineEventRepository;

    public List<TimelineEvent> getTimelineEvents(UUID relationshipId) {
        return timelineEventRepository.findByRelationshipIdOrderByEventDateAsc(relationshipId);
    }
}
