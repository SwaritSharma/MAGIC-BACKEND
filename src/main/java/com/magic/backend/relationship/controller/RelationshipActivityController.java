package com.magic.backend.relationship.controller;

import com.magic.backend.auth.security.UserPrincipal;
import com.magic.backend.relationship.dto.RelationshipActivityResponse;
import com.magic.backend.relationship.service.RelationshipActivityService;
import com.magic.backend.relationship.service.RelationshipService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/relationships/{relationshipId}/activities")
@RequiredArgsConstructor
public class RelationshipActivityController {

    private final RelationshipActivityService activityService;
    private final RelationshipService relationshipService;

    @GetMapping
    public ResponseEntity<Page<RelationshipActivityResponse>> getActivityFeed(
            @AuthenticationPrincipal UserPrincipal currentUser,
            @PathVariable UUID relationshipId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
            
        // Validate that user is part of the relationship
        relationshipService.validateMembership(relationshipId, currentUser.getId());
        
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<RelationshipActivityResponse> activities = activityService.getActivityFeed(relationshipId, pageable);
        
        return ResponseEntity.ok(activities);
    }
}
