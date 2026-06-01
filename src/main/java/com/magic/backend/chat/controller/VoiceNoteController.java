package com.magic.backend.chat.controller;

import com.magic.backend.auth.security.UserPrincipal;
import com.magic.backend.chat.dto.TranscriptionUpdateRequest;
import com.magic.backend.chat.dto.VoiceNoteResponse;
import com.magic.backend.chat.service.VoiceNoteService;
import com.magic.backend.common.dto.ApiResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/messages/{messageId}/voice-note")
@RequiredArgsConstructor
public class VoiceNoteController {

    private final VoiceNoteService voiceNoteService;

    @GetMapping
    public ResponseEntity<ApiResponse<VoiceNoteResponse>> getVoiceNote(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID messageId,
            HttpServletRequest servletRequest) {
        VoiceNoteResponse response = voiceNoteService.getVoiceNote(principal.getId(), messageId);
        return ResponseEntity.ok(ApiResponse.success("Voice note retrieved successfully", response, servletRequest.getRequestURI()));
    }

    @PutMapping
    public ResponseEntity<ApiResponse<VoiceNoteResponse>> updateTranscription(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID messageId,
            @Valid @RequestBody TranscriptionUpdateRequest request,
            HttpServletRequest servletRequest) {
        VoiceNoteResponse response = voiceNoteService.updateVoiceNoteTranscription(principal.getId(), messageId, request.getTranscription());
        return ResponseEntity.ok(ApiResponse.success("Voice note transcription updated successfully", response, servletRequest.getRequestURI()));
    }
}
