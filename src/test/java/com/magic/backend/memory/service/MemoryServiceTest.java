package com.magic.backend.memory.service;

import com.magic.backend.common.exception.ResourceNotFoundException;
import com.magic.backend.memory.dto.MemoryCreateRequest;
import com.magic.backend.memory.dto.MemoryResponse;
import com.magic.backend.memory.dto.MemoryUpdateRequest;
import com.magic.backend.memory.entity.Memory;
import com.magic.backend.memory.entity.MemoryType;
import com.magic.backend.memory.mapper.MemoryMapper;
import com.magic.backend.memory.repository.MemoryRepository;
import com.magic.backend.relationship.dto.RelationshipResponse;
import com.magic.backend.relationship.entity.Relationship;
import com.magic.backend.relationship.repository.RelationshipRepository;
import com.magic.backend.relationship.service.RelationshipService;
import com.magic.backend.user.entity.User;
import com.magic.backend.user.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MemoryServiceTest {

    @Mock
    private MemoryRepository memoryRepository;
    @Mock
    private UserRepository userRepository;
    @Mock
    private RelationshipRepository relationshipRepository;
    @Mock
    private RelationshipService relationshipService;
    @Mock
    private MemoryMapper memoryMapper;
    @Mock
    private com.magic.backend.music.service.SpotifyService spotifyService;

    @InjectMocks
    private MemoryService memoryService;

    private UUID userId;
    private UUID relationshipId;
    private UUID memoryId;
    private User user;
    private Relationship relationship;
    private Memory memory;

    @BeforeEach
    void setUp() {
        userId = UUID.randomUUID();
        relationshipId = UUID.randomUUID();
        memoryId = UUID.randomUUID();

        user = User.builder().email("test@example.com").build();
        user.setId(userId);

        relationship = Relationship.builder().name("Happy Relationship").build();
        relationship.setId(relationshipId);

        memory = Memory.builder()
                .title("Trip to Hawaii")
                .caption("Sunny beaches")
                .description("Wonderful vacation")
                .memoryDate(LocalDate.now())
                .isFavorite(false)
                .location("Honolulu")
                .type(MemoryType.TRIP)
                .relationship(relationship)
                .createdBy(user)
                .tags(new HashSet<>())
                .attachments(new ArrayList<>())
                .build();
        memory.setId(memoryId);
    }

    @Test
    void createMemory_Success() {
        MemoryCreateRequest request = MemoryCreateRequest.builder()
                .relationshipId(relationshipId)
                .title("Trip to Hawaii")
                .caption("Sunny beaches")
                .description("Wonderful vacation")
                .memoryDate(LocalDate.now())
                .isFavorite(false)
                .location("Honolulu")
                .type(MemoryType.TRIP)
                .build();

        MemoryResponse mockResponse = MemoryResponse.builder()
                .id(memoryId)
                .relationshipId(relationshipId)
                .title("Trip to Hawaii")
                .build();

        doNothing().when(relationshipService).validateMembership(userId, relationshipId);
        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        when(relationshipRepository.findById(relationshipId)).thenReturn(Optional.of(relationship));
        when(memoryRepository.save(any(Memory.class))).thenReturn(memory);
        when(memoryMapper.toResponse(any(Memory.class))).thenReturn(mockResponse);

        MemoryResponse result = memoryService.createMemory(userId, request);

        assertNotNull(result);
        assertEquals("Trip to Hawaii", result.getTitle());
        verify(memoryRepository).save(any(Memory.class));
    }

    @Test
    void getMemoryById_Success() {
        MemoryResponse mockResponse = MemoryResponse.builder()
                .id(memoryId)
                .relationshipId(relationshipId)
                .title("Trip to Hawaii")
                .build();

        when(memoryRepository.findById(memoryId)).thenReturn(Optional.of(memory));
        doNothing().when(relationshipService).validateMembership(userId, relationshipId);
        when(memoryMapper.toResponse(memory)).thenReturn(mockResponse);

        MemoryResponse result = memoryService.getMemoryById(userId, memoryId);

        assertNotNull(result);
        assertEquals("Trip to Hawaii", result.getTitle());
    }

    @Test
    void getMemoryById_AccessDenied_ThrowsException() {
        when(memoryRepository.findById(memoryId)).thenReturn(Optional.of(memory));
        doThrow(new org.springframework.security.access.AccessDeniedException("Denied"))
                .when(relationshipService).validateMembership(userId, relationshipId);

        assertThrows(org.springframework.security.access.AccessDeniedException.class, 
                () -> memoryService.getMemoryById(userId, memoryId));
        verify(memoryMapper, never()).toResponse(any());
    }

    @Test
    void updateMemory_Success() {
        MemoryUpdateRequest request = MemoryUpdateRequest.builder()
                .title("Updated Hawaii Trip")
                .memoryDate(LocalDate.now())
                .isFavorite(true)
                .build();

        MemoryResponse mockResponse = MemoryResponse.builder()
                .id(memoryId)
                .title("Updated Hawaii Trip")
                .isFavorite(true)
                .build();

        when(memoryRepository.findById(memoryId)).thenReturn(Optional.of(memory));
        doNothing().when(relationshipService).validateMembership(userId, relationshipId);
        when(memoryRepository.save(any(Memory.class))).thenReturn(memory);
        when(memoryMapper.toResponse(any(Memory.class))).thenReturn(mockResponse);

        MemoryResponse result = memoryService.updateMemory(userId, memoryId, request);

        assertNotNull(result);
        assertEquals("Updated Hawaii Trip", result.getTitle());
        assertTrue(result.isFavorite());
    }

    @Test
    void deleteMemory_Success() {
        when(memoryRepository.findById(memoryId)).thenReturn(Optional.of(memory));
        doNothing().when(relationshipService).validateMembership(userId, relationshipId);

        memoryService.deleteMemory(userId, memoryId);

        verify(memoryRepository).delete(memory);
    }

    @Test
    void toggleFavorite_Success() {
        MemoryResponse mockResponse = MemoryResponse.builder()
                .id(memoryId)
                .isFavorite(true)
                .build();

        when(memoryRepository.findById(memoryId)).thenReturn(Optional.of(memory));
        doNothing().when(relationshipService).validateMembership(userId, relationshipId);
        when(memoryRepository.save(any(Memory.class))).thenReturn(memory);
        when(memoryMapper.toResponse(any(Memory.class))).thenReturn(mockResponse);

        MemoryResponse result = memoryService.toggleFavorite(userId, memoryId);

        assertNotNull(result);
        assertTrue(result.isFavorite());
    }

    @Test
    void searchMemories_Success() {
        Pageable pageable = PageRequest.of(0, 10);
        Page<Memory> page = new PageImpl<>(List.of(memory));
        MemoryResponse mockResponse = MemoryResponse.builder().title("Trip to Hawaii").build();

        doNothing().when(relationshipService).validateMembership(userId, relationshipId);
        when(memoryRepository.searchMemories(relationshipId, "Hawaii", null, null, null, null, pageable)).thenReturn(page);
        when(memoryMapper.toResponse(memory)).thenReturn(mockResponse);

        Page<MemoryResponse> result = memoryService.searchMemories(userId, relationshipId, "Hawaii", null, null, null, null, pageable);

        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        assertEquals("Trip to Hawaii", result.getContent().get(0).getTitle());
    }
}
