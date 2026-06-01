package com.magic.backend.memory.controller;

import com.magic.backend.auth.security.UserPrincipal;
import com.magic.backend.common.dto.ApiResponse;
import com.magic.backend.memory.dto.MemoryCommentRequest;
import com.magic.backend.memory.dto.MemoryCommentResponse;
import com.magic.backend.memory.service.MemoryCommentService;
import jakarta.servlet.http.HttpServletRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.time.OffsetDateTime;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MemoryCommentControllerTest {

    @Mock
    private MemoryCommentService memoryCommentService;

    @Mock
    private HttpServletRequest servletRequest;

    @InjectMocks
    private MemoryCommentController memoryCommentController;

    private UserPrincipal principal;
    private UUID userId;
    private UUID memoryId;
    private UUID commentId;

    @BeforeEach
    void setUp() {
        userId = UUID.randomUUID();
        memoryId = UUID.randomUUID();
        commentId = UUID.randomUUID();
        principal = new UserPrincipal(userId, "commenter@example.com", "pass", Collections.emptyList(), true, Collections.emptyMap());
        when(servletRequest.getRequestURI()).thenReturn("/api/v1/memories/" + memoryId + "/comments");
    }

    @Test
    void addComment_Success() {
        MemoryCommentRequest request = MemoryCommentRequest.builder()
                .content("Cute couple!")
                .build();

        MemoryCommentResponse mockResponse = MemoryCommentResponse.builder()
                .id(commentId)
                .memoryId(memoryId)
                .authorId(userId)
                .content("Cute couple!")
                .build();

        when(memoryCommentService.addComment(eq(userId), eq(memoryId), any(MemoryCommentRequest.class))).thenReturn(mockResponse);

        ResponseEntity<ApiResponse<MemoryCommentResponse>> response = memoryCommentController.addComment(principal, memoryId, request, servletRequest);

        assertNotNull(response);
        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertTrue(response.getBody().isSuccess());
        assertEquals("Cute couple!", response.getBody().getData().getContent());
    }

    @Test
    void getComments_Success() {
        MemoryCommentResponse mockResponse = MemoryCommentResponse.builder()
                .id(commentId)
                .content("Cute couple!")
                .build();

        when(memoryCommentService.getCommentsByMemoryId(userId, memoryId)).thenReturn(List.of(mockResponse));

        ResponseEntity<ApiResponse<List<MemoryCommentResponse>>> response = memoryCommentController.getComments(principal, memoryId, servletRequest);

        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(1, response.getBody().getData().size());
        assertEquals("Cute couple!", response.getBody().getData().get(0).getContent());
    }

    @Test
    void updateComment_Success() {
        MemoryCommentRequest request = MemoryCommentRequest.builder()
                .content("Cutest couple ever!")
                .build();

        MemoryCommentResponse mockResponse = MemoryCommentResponse.builder()
                .id(commentId)
                .content("Cutest couple ever!")
                .edited(true)
                .editedAt(OffsetDateTime.now())
                .build();

        when(memoryCommentService.updateComment(eq(userId), eq(commentId), any(MemoryCommentRequest.class))).thenReturn(mockResponse);

        ResponseEntity<ApiResponse<MemoryCommentResponse>> response = memoryCommentController.updateComment(principal, commentId, request, servletRequest);

        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("Cutest couple ever!", response.getBody().getData().getContent());
        assertTrue(response.getBody().getData().isEdited());
    }

    @Test
    void deleteComment_Success() {
        doNothing().when(memoryCommentService).deleteComment(userId, commentId);

        ResponseEntity<ApiResponse<Void>> response = memoryCommentController.deleteComment(principal, commentId, servletRequest);

        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertTrue(response.getBody().isSuccess());
        verify(memoryCommentService).deleteComment(userId, commentId);
    }
}
