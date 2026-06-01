package com.magic.backend.tuffy.voice.controller;

import com.magic.backend.auth.security.UserPrincipal;
import com.magic.backend.relationship.service.RelationshipService;
import com.magic.backend.tuffy.voice.dto.SpeakRequest;
import com.magic.backend.tuffy.voice.dto.TranscribeRequest;
import com.magic.backend.tuffy.voice.dto.VoiceChatRequest;
import com.magic.backend.tuffy.voice.dto.VoiceChatResponse;
import com.magic.backend.tuffy.voice.entity.VoiceSession;
import com.magic.backend.tuffy.voice.repository.VoiceSessionRepository;
import com.magic.backend.tuffy.voice.service.TuffyVoiceService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/tuffy/voice")
@RequiredArgsConstructor
@Slf4j
public class TuffyVoiceController {

    private final TuffyVoiceService voiceService;
    private final VoiceSessionRepository sessionRepository;
    private final RelationshipService relationshipService;

    @PostMapping(value = "/chat", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<VoiceChatResponse> chat(
            @AuthenticationPrincipal UserPrincipal currentUser,
            @ModelAttribute VoiceChatRequest request) {
        
        return ResponseEntity.ok(voiceService.processVoiceChat(currentUser.getId(), request));
    }

    @GetMapping("/sessions")
    public ResponseEntity<List<VoiceSession>> getSessions(
            @AuthenticationPrincipal UserPrincipal currentUser,
            @RequestParam UUID relationshipId) {
        
        relationshipService.validateMembership(currentUser.getId(), relationshipId);
        return ResponseEntity.ok(sessionRepository.findByUserIdAndRelationshipId(currentUser.getId(), relationshipId));
    }

    // Endpoints for /transcribe and /speak and /history can be added here as needed for MVP expansion
}
