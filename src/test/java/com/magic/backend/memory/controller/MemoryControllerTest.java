package com.magic.backend.memory.controller;

import com.magic.backend.auth.security.UserPrincipal;
import com.magic.backend.common.dto.ApiResponse;
import com.magic.backend.memory.dto.MemoryCreateRequest;
import com.magic.backend.memory.dto.MemoryResponse;
import com.magic.backend.memory.dto.MemoryUpdateRequest;
import com.magic.backend.memory.entity.MemoryType;
import com.magic.backend.memory.service.MemoryService;
import jakarta.servlet.http.HttpServletRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.*;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MemoryControllerTest {

    @Mock
    private MemoryService memoryService;

    @Mock
    private HttpServletRequest servletRequest;

    @InjectMocks
    private MemoryController memoryController;

    private UserPrincipal principal;
    private UUID userId;
    private UUID relationshipId;
    private UUID memoryId;

    @BeforeEach
    void setUp() {
        userId = UUID.randomUUID();
        relationshipId = UUID.randomUUID();
        memoryId = UUID.randomUUID();
        principal = new UserPrincipal(userId, "partner@example.com", "pass", Collections.emptyList(), true, Collections.emptyMap());
        when(servletRequest.getRequestURI()).thenReturn("/api/v1/memories");
    }

    @Test
    void createMemory_Success() {
        MemoryCreateRequest request = MemoryCreateRequest.builder()
                .relationshipId(relationshipId)
                .title("Ski Trip")
                .memoryDate(LocalDate.now())
                .build();

        MemoryResponse mockResponse = MemoryResponse.builder()
                .id(memoryId)
                .relationshipId(relationshipId)
                .title("Ski Trip")
                .build();

        when(memoryService.createMemory(eq(userId), any(MemoryCreateRequest.class))).thenReturn(mockResponse);

        ResponseEntity<ApiResponse<MemoryResponse>> response = memoryController.createMemory(principal, request, servletRequest);

        assertNotNull(response);
        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertTrue(response.getBody().isSuccess());
        assertEquals("Ski Trip", response.getBody().getData().getTitle());
    }

    @Test
    void getMemoryById_Success() {
        MemoryResponse mockResponse = MemoryResponse.builder()
                .id(memoryId)
                .title("Ski Trip")
                .build();

        when(memoryService.getMemoryById(userId, memoryId)).thenReturn(mockResponse);

        ResponseEntity<ApiResponse<MemoryResponse>> response = memoryController.getMemoryById(principal, memoryId, servletRequest);

        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("Ski Trip", response.getBody().getData().getTitle());
    }

    @Test
    void updateMemory_Success() {
        MemoryUpdateRequest request = MemoryUpdateRequest.builder()
                .title("Alpine Skiing")
                .memoryDate(LocalDate.now())
                .build();

        MemoryResponse mockResponse = MemoryResponse.builder()
                .id(memoryId)
                .title("Alpine Skiing")
                .build();

        when(memoryService.updateMemory(eq(userId), eq(memoryId), any(MemoryUpdateRequest.class))).thenReturn(mockResponse);

        ResponseEntity<ApiResponse<MemoryResponse>> response = memoryController.updateMemory(principal, memoryId, request, servletRequest);

        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("Alpine Skiing", response.getBody().getData().getTitle());
    }

    @Test
    void deleteMemory_Success() {
        doNothing().when(memoryService).deleteMemory(userId, memoryId);

        ResponseEntity<ApiResponse<Void>> response = memoryController.deleteMemory(principal, memoryId, servletRequest);

        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertTrue(response.getBody().isSuccess());
        verify(memoryService).deleteMemory(userId, memoryId);
    }

    @Test
    void toggleFavorite_Success() {
        MemoryResponse mockResponse = MemoryResponse.builder()
                .id(memoryId)
                .isFavorite(true)
                .build();

        when(memoryService.toggleFavorite(userId, memoryId)).thenReturn(mockResponse);

        ResponseEntity<ApiResponse<MemoryResponse>> response = memoryController.toggleFavorite(principal, memoryId, servletRequest);

        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertTrue(response.getBody().getData().isFavorite());
    }

    @Test
    void searchMemories_Success() {
        Pageable pageable = PageRequest.of(0, 20, Sort.by("memoryDate").descending().and(Sort.by("createdAt").descending()));
        Page<MemoryResponse> page = new PageImpl<>(List.of(
                MemoryResponse.builder().title("Ski Trip").build()
        ));

        when(memoryService.searchMemories(userId, relationshipId, "Ski", null, null, null, null, pageable)).thenReturn(page);

        ResponseEntity<ApiResponse<Page<MemoryResponse>>> response = memoryController.searchMemories(
                principal, relationshipId, "Ski", null, null, null, null, 0, 20, servletRequest);

        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(1, response.getBody().getData().getTotalElements());
        assertEquals("Ski Trip", response.getBody().getData().getContent().get(0).getTitle());
    }
}
