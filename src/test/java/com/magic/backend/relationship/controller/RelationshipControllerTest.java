package com.magic.backend.relationship.controller;

import com.magic.backend.auth.security.UserPrincipal;
import com.magic.backend.common.dto.ApiResponse;
import com.magic.backend.relationship.dto.RelationshipCreateRequest;
import com.magic.backend.relationship.dto.RelationshipResponse;
import com.magic.backend.relationship.service.RelationshipService;
import jakarta.servlet.http.HttpServletRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import java.util.Collections;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RelationshipControllerTest {

    @Mock
    private RelationshipService relationshipService;

    @Mock
    private HttpServletRequest servletRequest;

    @InjectMocks
    private RelationshipController relationshipController;

    private UserPrincipal principal;
    private UUID userId;

    @BeforeEach
    void setUp() {
        userId = UUID.randomUUID();
        principal = new UserPrincipal(userId, "creator@example.com", "encodedHash", Collections.emptyList(), true, Collections.emptyMap());
        when(servletRequest.getRequestURI()).thenReturn("/api/v1/relationships/mock");
    }

    @Test
    void createRelationship_Success() {
        RelationshipCreateRequest request = RelationshipCreateRequest.builder()
                .name("Our Universe")
                .partnerEmail("partner@example.com")
                .build();

        RelationshipResponse responseDto = RelationshipResponse.builder()
                .id(UUID.randomUUID())
                .name("Our Universe")
                .status("ACTIVE")
                .build();

        when(relationshipService.createRelationship(eq(userId), any(RelationshipCreateRequest.class))).thenReturn(responseDto);

        ResponseEntity<ApiResponse<RelationshipResponse>> response = relationshipController.createRelationship(principal, request, servletRequest);

        assertNotNull(response);
        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(true, response.getBody().isSuccess());
        assertEquals("Our Universe", response.getBody().getData().getName());
        assertEquals("ACTIVE", response.getBody().getData().getStatus());
    }

    @Test
    void getCurrentRelationship_Success() {
        RelationshipResponse responseDto = RelationshipResponse.builder()
                .id(UUID.randomUUID())
                .name("Our Universe")
                .status("ACTIVE")
                .build();

        when(relationshipService.getCurrentRelationship(userId)).thenReturn(responseDto);

        ResponseEntity<ApiResponse<RelationshipResponse>> response = relationshipController.getCurrentRelationship(principal, servletRequest);

        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(true, response.getBody().isSuccess());
        assertEquals("Our Universe", response.getBody().getData().getName());
    }
}
