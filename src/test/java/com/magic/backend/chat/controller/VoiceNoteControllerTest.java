package com.magic.backend.chat.controller;

import com.magic.backend.auth.security.UserPrincipal;
import com.magic.backend.chat.dto.TranscriptionUpdateRequest;
import com.magic.backend.chat.dto.VoiceNoteResponse;
import com.magic.backend.chat.service.VoiceNoteService;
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
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class VoiceNoteControllerTest {

    @Mock
    private VoiceNoteService voiceNoteService;

    @Mock
    private HttpServletRequest servletRequest;

    @InjectMocks
    private VoiceNoteController voiceNoteController;

    private UserPrincipal principal;
    private UUID userId;
    private UUID messageId;

    @BeforeEach
    void setUp() {
        userId = UUID.randomUUID();
        messageId = UUID.randomUUID();
        principal = new UserPrincipal(userId, "test@example.com", "hash", Collections.emptyList(), true, Collections.emptyMap());
        when(servletRequest.getRequestURI()).thenReturn("/api/v1/messages/" + messageId + "/voice-note");
    }

    @Test
    void getVoiceNote_Success() {
        VoiceNoteResponse mockResponse = VoiceNoteResponse.builder()
                .id(UUID.randomUUID())
                .messageId(messageId)
                .audioUrl("https://example.com/audio.mp3")
                .durationSeconds(15)
                .transcription("Hello from testing")
                .build();

        when(voiceNoteService.getVoiceNote(userId, messageId)).thenReturn(mockResponse);

        ResponseEntity<ApiResponse<VoiceNoteResponse>> response = voiceNoteController.getVoiceNote(principal, messageId, servletRequest);

        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertTrue(response.getBody().isSuccess());
        assertEquals("https://example.com/audio.mp3", response.getBody().getData().getAudioUrl());
        assertEquals("Hello from testing", response.getBody().getData().getTranscription());
    }

    @Test
    void updateTranscription_Success() {
        TranscriptionUpdateRequest request = new TranscriptionUpdateRequest("Corrected transcription text");

        VoiceNoteResponse mockResponse = VoiceNoteResponse.builder()
                .id(UUID.randomUUID())
                .messageId(messageId)
                .audioUrl("https://example.com/audio.mp3")
                .durationSeconds(15)
                .transcription("Corrected transcription text")
                .build();

        when(voiceNoteService.updateVoiceNoteTranscription(userId, messageId, "Corrected transcription text")).thenReturn(mockResponse);

        ResponseEntity<ApiResponse<VoiceNoteResponse>> response = voiceNoteController.updateTranscription(principal, messageId, request, servletRequest);

        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertTrue(response.getBody().isSuccess());
        assertEquals("Corrected transcription text", response.getBody().getData().getTranscription());
    }
}
