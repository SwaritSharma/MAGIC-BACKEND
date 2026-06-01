package com.magic.backend.chat.controller;

import com.magic.backend.auth.security.UserPrincipal;
import com.magic.backend.chat.dto.ReactionRequest;
import com.magic.backend.chat.dto.ReactionResponse;
import com.magic.backend.chat.service.ReactionService;
import com.magic.backend.common.dto.ApiResponse;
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
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ReactionControllerTest {

    @Mock
    private ReactionService reactionService;

    @Mock
    private HttpServletRequest servletRequest;

    @InjectMocks
    private ReactionController reactionController;

    private UserPrincipal principal;
    private UUID userId;
    private UUID messageId;

    @BeforeEach
    void setUp() {
        userId = UUID.randomUUID();
        messageId = UUID.randomUUID();
        principal = new UserPrincipal(userId, "test@example.com", "hash", Collections.emptyList(), true, Collections.emptyMap());
        when(servletRequest.getRequestURI()).thenReturn("/api/v1/messages/" + messageId + "/reactions");
    }

    @Test
    void addReaction_Success() {
        ReactionRequest request = ReactionRequest.builder()
                .reactionEmoji("❤️")
                .build();

        ReactionResponse mockResponse = ReactionResponse.builder()
                .id(UUID.randomUUID())
                .messageId(messageId)
                .userId(userId)
                .reactionEmoji("❤️")
                .build();

        when(reactionService.addReaction(eq(userId), eq(messageId), any(ReactionRequest.class))).thenReturn(mockResponse);

        ResponseEntity<ApiResponse<ReactionResponse>> response = reactionController.addReaction(principal, messageId, request, servletRequest);

        assertNotNull(response);
        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertTrue(response.getBody().isSuccess());
        assertEquals("❤️", response.getBody().getData().getReactionEmoji());
    }

    @Test
    void getReactions_Success() {
        ReactionResponse mockResponse = ReactionResponse.builder()
                .id(UUID.randomUUID())
                .messageId(messageId)
                .userId(userId)
                .reactionEmoji("❤️")
                .build();

        when(reactionService.getReactions(userId, messageId)).thenReturn(List.of(mockResponse));

        ResponseEntity<ApiResponse<List<ReactionResponse>>> response = reactionController.getReactions(principal, messageId, servletRequest);

        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(1, response.getBody().getData().size());
        assertEquals("❤️", response.getBody().getData().get(0).getReactionEmoji());
    }

    @Test
    void removeReaction_Success() {
        UUID reactionId = UUID.randomUUID();

        doNothing().when(reactionService).removeReaction(userId, messageId, reactionId);

        ResponseEntity<ApiResponse<Void>> response = reactionController.removeReaction(principal, messageId, reactionId, servletRequest);

        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertTrue(response.getBody().isSuccess());
        verify(reactionService).removeReaction(userId, messageId, reactionId);
    }
}
