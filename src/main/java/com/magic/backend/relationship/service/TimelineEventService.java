package com.magic.backend.relationship.service;

import com.magic.backend.common.exception.ResourceNotFoundException;
import com.magic.backend.relationship.dto.RelationshipResponse;
import com.magic.backend.relationship.dto.TimelineEventRequest;
import com.magic.backend.relationship.dto.TimelineEventResponse;
import com.magic.backend.relationship.entity.Relationship;
import com.magic.backend.relationship.entity.TimelineEvent;
import com.magic.backend.relationship.mapper.TimelineEventMapper;
import com.magic.backend.relationship.repository.RelationshipRepository;
import com.magic.backend.relationship.repository.TimelineEventRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class TimelineEventService {

    private final TimelineEventRepository timelineEventRepository;
    private final RelationshipRepository relationshipRepository;
    private final RelationshipService relationshipService;
    private final TimelineEventMapper timelineEventMapper;

    @Transactional
    public TimelineEventResponse createEvent(UUID currentUserId, TimelineEventRequest request) {
        RelationshipResponse activeRel = relationshipService.getCurrentRelationship(currentUserId);
        Relationship relationship = relationshipRepository.findById(activeRel.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Active relationship not found"));

        TimelineEvent event = TimelineEvent.builder()
                .relationship(relationship)
                .title(request.getTitle())
                .description(request.getDescription())
                .eventDate(request.getEventDate())
                .category(request.getCategory())
                .build();

        TimelineEvent saved = timelineEventRepository.save(event);
        log.info("Timeline event '{}' created for relationship ID {}", saved.getTitle(), activeRel.getId());
        return timelineEventMapper.toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<TimelineEventResponse> getEvents(UUID currentUserId) {
        RelationshipResponse activeRel = relationshipService.getCurrentRelationship(currentUserId);
        
        List<TimelineEvent> events = timelineEventRepository
                .findByRelationshipIdOrderByEventDateDesc(activeRel.getId());

        return events.stream()
                .map(timelineEventMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public TimelineEventResponse getEvent(UUID currentUserId, UUID eventId) {
        TimelineEvent event = timelineEventRepository.findById(eventId)
                .orElseThrow(() -> new ResourceNotFoundException("Timeline event not found: " + eventId));

        relationshipService.validateMembership(currentUserId, event.getRelationship().getId());
        return timelineEventMapper.toResponse(event);
    }

    @Transactional
    public TimelineEventResponse updateEvent(UUID currentUserId, UUID eventId, TimelineEventRequest request) {
        TimelineEvent event = timelineEventRepository.findById(eventId)
                .orElseThrow(() -> new ResourceNotFoundException("Timeline event not found: " + eventId));

        relationshipService.validateMembership(currentUserId, event.getRelationship().getId());

        timelineEventMapper.updateEntityFromDto(request, event);
        TimelineEvent saved = timelineEventRepository.save(event);
        log.info("Timeline event ID {} updated: '{}'", eventId, saved.getTitle());
        return timelineEventMapper.toResponse(saved);
    }

    @Transactional
    public void deleteEvent(UUID currentUserId, UUID eventId) {
        TimelineEvent event = timelineEventRepository.findById(eventId)
                .orElseThrow(() -> new ResourceNotFoundException("Timeline event not found: " + eventId));

        relationshipService.validateMembership(currentUserId, event.getRelationship().getId());

        timelineEventRepository.delete(event);
        log.info("Timeline event ID {} deleted successfully", eventId);
    }
}
