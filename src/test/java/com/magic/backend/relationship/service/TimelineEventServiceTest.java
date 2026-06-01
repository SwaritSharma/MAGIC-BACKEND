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
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;
import java.time.LocalDate;
import java.util.Collections;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TimelineEventServiceTest {

    @Mock
    private TimelineEventRepository timelineEventRepository;
    @Mock
    private RelationshipRepository relationshipRepository;
    @Mock
    private RelationshipService relationshipService;
    @Mock
    private TimelineEventMapper timelineEventMapper;

    @InjectMocks
    private TimelineEventService timelineEventService;

    private UUID userId;
    private UUID relationshipId;
    private Relationship relationship;
    private TimelineEvent event;
    private UUID eventId;

    @BeforeEach
    void setUp() {
        userId = UUID.randomUUID();
        relationshipId = UUID.randomUUID();
        eventId = UUID.randomUUID();

        relationship = Relationship.builder().name("Universe").build();
        relationship.setId(relationshipId);

        event = TimelineEvent.builder()
                .relationship(relationship)
                .title("First Date")
                .eventDate(LocalDate.now())
                .build();
        event.setId(eventId);
    }

    @Test
    void createEvent_Success() {
        TimelineEventRequest request = TimelineEventRequest.builder()
                .title("First Date")
                .eventDate(LocalDate.now())
                .build();

        RelationshipResponse activeRel = RelationshipResponse.builder().id(relationshipId).build();

        when(relationshipService.getCurrentRelationship(userId)).thenReturn(activeRel);
        when(relationshipRepository.findById(relationshipId)).thenReturn(Optional.of(relationship));
        when(timelineEventRepository.save(any(TimelineEvent.class))).thenReturn(event);
        when(timelineEventMapper.toResponse(any(TimelineEvent.class))).thenReturn(
                TimelineEventResponse.builder().id(eventId).relationshipId(relationshipId).title("First Date").build()
        );

        TimelineEventResponse response = timelineEventService.createEvent(userId, request);

        assertNotNull(response);
        assertEquals("First Date", response.getTitle());
        verify(timelineEventRepository, times(1)).save(any(TimelineEvent.class));
    }

    @Test
    void getEvent_Success() {
        when(timelineEventRepository.findById(eventId)).thenReturn(Optional.of(event));
        doNothing().when(relationshipService).validateMembership(userId, relationshipId);
        when(timelineEventMapper.toResponse(event)).thenReturn(
                TimelineEventResponse.builder().id(eventId).relationshipId(relationshipId).title("First Date").build()
        );

        TimelineEventResponse response = timelineEventService.getEvent(userId, eventId);

        assertNotNull(response);
        assertEquals("First Date", response.getTitle());
    }

    @Test
    void getEvent_Unauthorized_ThrowsException() {
        when(timelineEventRepository.findById(eventId)).thenReturn(Optional.of(event));
        doThrow(new AccessDeniedException("Access Denied")).when(relationshipService).validateMembership(userId, relationshipId);

        assertThrows(AccessDeniedException.class, () -> timelineEventService.getEvent(userId, eventId));
    }

    @Test
    void deleteEvent_Success() {
        when(timelineEventRepository.findById(eventId)).thenReturn(Optional.of(event));
        doNothing().when(relationshipService).validateMembership(userId, relationshipId);

        timelineEventService.deleteEvent(userId, eventId);

        verify(timelineEventRepository, times(1)).delete(event);
    }
}
