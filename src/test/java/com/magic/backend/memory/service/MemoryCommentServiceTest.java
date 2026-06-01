package com.magic.backend.memory.service;

import com.magic.backend.common.exception.ResourceNotFoundException;
import com.magic.backend.memory.dto.MemoryCommentRequest;
import com.magic.backend.memory.dto.MemoryCommentResponse;
import com.magic.backend.memory.entity.Memory;
import com.magic.backend.memory.entity.MemoryComment;
import com.magic.backend.memory.mapper.MemoryCommentMapper;
import com.magic.backend.memory.repository.MemoryCommentRepository;
import com.magic.backend.memory.repository.MemoryRepository;
import com.magic.backend.relationship.entity.Relationship;
import com.magic.backend.relationship.service.RelationshipService;
import com.magic.backend.user.entity.User;
import com.magic.backend.user.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MemoryCommentServiceTest {

    @Mock
    private MemoryCommentRepository memoryCommentRepository;
    @Mock
    private MemoryRepository memoryRepository;
    @Mock
    private UserRepository userRepository;
    @Mock
    private RelationshipService relationshipService;
    @Mock
    private MemoryCommentMapper memoryCommentMapper;

    @InjectMocks
    private MemoryCommentService memoryCommentService;

    private UUID userId;
    private UUID memoryId;
    private UUID commentId;
    private UUID relationshipId;
    private User user;
    private Relationship relationship;
    private Memory memory;
    private MemoryComment comment;

    @BeforeEach
    void setUp() {
        userId = UUID.randomUUID();
        memoryId = UUID.randomUUID();
        commentId = UUID.randomUUID();
        relationshipId = UUID.randomUUID();

        user = User.builder().email("commenter@example.com").build();
        user.setId(userId);

        relationship = Relationship.builder().name("Happy Couples").build();
        relationship.setId(relationshipId);

        memory = Memory.builder()
                .title("Trip to France")
                .relationship(relationship)
                .build();
        memory.setId(memoryId);

        comment = MemoryComment.builder()
                .memory(memory)
                .author(user)
                .content("I love this picture!")
                .edited(false)
                .build();
        comment.setId(commentId);
    }

    @Test
    void addComment_Success() {
        MemoryCommentRequest request = MemoryCommentRequest.builder()
                .content("I love this picture!")
                .build();

        MemoryCommentResponse mockResponse = MemoryCommentResponse.builder()
                .id(commentId)
                .memoryId(memoryId)
                .authorId(userId)
                .content("I love this picture!")
                .build();

        when(memoryRepository.findById(memoryId)).thenReturn(Optional.of(memory));
        doNothing().when(relationshipService).validateMembership(userId, relationshipId);
        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        when(memoryCommentRepository.save(any(MemoryComment.class))).thenReturn(comment);
        when(memoryCommentMapper.toResponse(any(MemoryComment.class))).thenReturn(mockResponse);

        MemoryCommentResponse result = memoryCommentService.addComment(userId, memoryId, request);

        assertNotNull(result);
        assertEquals("I love this picture!", result.getContent());
        verify(memoryCommentRepository).save(any(MemoryComment.class));
    }

    @Test
    void getCommentsByMemoryId_Success() {
        MemoryCommentResponse mockResponse = MemoryCommentResponse.builder()
                .id(commentId)
                .content("I love this picture!")
                .build();

        when(memoryRepository.findById(memoryId)).thenReturn(Optional.of(memory));
        doNothing().when(relationshipService).validateMembership(userId, relationshipId);
        when(memoryCommentRepository.findByMemoryId(memoryId)).thenReturn(List.of(comment));
        when(memoryCommentMapper.toResponse(comment)).thenReturn(mockResponse);

        List<MemoryCommentResponse> result = memoryCommentService.getCommentsByMemoryId(userId, memoryId);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("I love this picture!", result.get(0).getContent());
    }

    @Test
    void updateComment_Success() {
        MemoryCommentRequest request = MemoryCommentRequest.builder()
                .content("Super awesome pic!")
                .build();

        MemoryCommentResponse mockResponse = MemoryCommentResponse.builder()
                .id(commentId)
                .content("Super awesome pic!")
                .edited(true)
                .editedAt(OffsetDateTime.now())
                .build();

        when(memoryCommentRepository.findById(commentId)).thenReturn(Optional.of(comment));
        doNothing().when(relationshipService).validateMembership(userId, relationshipId);
        when(memoryCommentRepository.save(any(MemoryComment.class))).thenReturn(comment);
        when(memoryCommentMapper.toResponse(any(MemoryComment.class))).thenReturn(mockResponse);

        MemoryCommentResponse result = memoryCommentService.updateComment(userId, commentId, request);

        assertNotNull(result);
        assertEquals("Super awesome pic!", result.getContent());
        assertTrue(result.isEdited());
        assertNotNull(result.getEditedAt());
    }

    @Test
    void updateComment_StrangerUser_ThrowsException() {
        UUID strangerId = UUID.randomUUID();
        MemoryCommentRequest request = MemoryCommentRequest.builder().content("Hacked").build();

        when(memoryCommentRepository.findById(commentId)).thenReturn(Optional.of(comment));

        // Expect ResourceNotFoundException to hide details/prevent stranger updates
        assertThrows(ResourceNotFoundException.class, 
                () -> memoryCommentService.updateComment(strangerId, commentId, request));

        verify(memoryCommentRepository, never()).save(any());
    }

    @Test
    void deleteComment_Success() {
        when(memoryCommentRepository.findById(commentId)).thenReturn(Optional.of(comment));
        doNothing().when(relationshipService).validateMembership(userId, relationshipId);

        memoryCommentService.deleteComment(userId, commentId);

        verify(memoryCommentRepository).delete(comment);
    }
}
