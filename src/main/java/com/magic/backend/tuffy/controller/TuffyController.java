package com.magic.backend.tuffy.controller;

import com.magic.backend.auth.security.UserPrincipal;
import com.magic.backend.relationship.repository.RelationshipRepository;
import com.magic.backend.relationship.service.RelationshipService;
import com.magic.backend.tuffy.engine.ContextBuilderService;
import com.magic.backend.tuffy.engine.SystemPromptBuilder;
import com.magic.backend.tuffy.entity.TuffyInsight;
import com.magic.backend.tuffy.entity.TuffyMessage;
import com.magic.backend.tuffy.entity.TuffyRecommendation;
import com.magic.backend.tuffy.provider.AiProvider;
import com.magic.backend.tuffy.repository.TuffyInsightRepository;
import com.magic.backend.tuffy.repository.TuffyMessageRepository;
import com.magic.backend.tuffy.repository.TuffyRecommendationRepository;
import com.magic.backend.user.entity.UserPreference;
import com.magic.backend.user.repository.UserPreferenceRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/tuffy")
@RequiredArgsConstructor
@Slf4j
public class TuffyController {

    private final AiProvider aiProvider;
    private final ContextBuilderService contextBuilderService;
    private final SystemPromptBuilder promptBuilder;
    private final RelationshipService relationshipService;
    private final RelationshipRepository relationshipRepository;
    private final UserPreferenceRepository userPreferenceRepository;
    
    private final TuffyMessageRepository messageRepository;
    private final TuffyRecommendationRepository recommendationRepository;
    private final TuffyInsightRepository insightRepository;

    @PostMapping("/chat")
    public ResponseEntity<Map<String, String>> chat(
            @AuthenticationPrincipal UserPrincipal currentUser,
            @RequestBody Map<String, String> request) {
            
        UUID relationshipId = UUID.fromString(request.get("relationshipId"));
        String userMessage = request.get("message");
        
        // Security: Ensure user belongs to the relationship
        relationshipService.validateMembership(currentUser.getId(), relationshipId);
        
        UserPreference pref = userPreferenceRepository.findByUserId(currentUser.getId()).orElse(null);
        var relationship = relationshipRepository.findById(relationshipId).orElseThrow();
        
        String context = contextBuilderService.buildContextPackage(relationshipId, currentUser.getId(), userMessage);
        String systemPrompt = promptBuilder.buildPrompt(pref, relationship, "Normal");
        
        String response = aiProvider.generateResponse(systemPrompt, context, userMessage);
        
        return ResponseEntity.ok(Map.of("response", response));
    }

    @GetMapping("/history/{sessionId}")
    public ResponseEntity<List<TuffyMessage>> getHistory(
            @AuthenticationPrincipal UserPrincipal currentUser,
            @PathVariable UUID sessionId) {
        // MVP: Add security check for session ownership here
        return ResponseEntity.ok(messageRepository.findBySessionIdOrderByCreatedAtAsc(sessionId));
    }

    @GetMapping("/recommendations")
    public ResponseEntity<Page<TuffyRecommendation>> getRecommendations(
            @AuthenticationPrincipal UserPrincipal currentUser,
            @RequestParam UUID relationshipId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        
        relationshipService.validateMembership(currentUser.getId(), relationshipId);
        
        Page<TuffyRecommendation> recs = recommendationRepository
                .findByRelationshipIdAndUserIdAndIsDismissedFalseAndIsCompletedFalse(
                        relationshipId, currentUser.getId(), PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt")));
        return ResponseEntity.ok(recs);
    }

    @GetMapping("/insights")
    public ResponseEntity<List<TuffyInsight>> getInsights(
            @AuthenticationPrincipal UserPrincipal currentUser,
            @RequestParam UUID relationshipId) {
        
        relationshipService.validateMembership(currentUser.getId(), relationshipId);
        
        return ResponseEntity.ok(insightRepository.findByRelationshipId(relationshipId));
    }
}
