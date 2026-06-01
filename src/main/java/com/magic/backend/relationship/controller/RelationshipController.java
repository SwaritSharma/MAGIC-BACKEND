package com.magic.backend.relationship.controller;

import com.magic.backend.auth.security.UserPrincipal;
import com.magic.backend.common.dto.ApiResponse;
import com.magic.backend.relationship.dto.RelationshipCreateRequest;
import com.magic.backend.relationship.dto.RelationshipResponse;
import com.magic.backend.relationship.service.RelationshipService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/relationships")
@RequiredArgsConstructor
public class RelationshipController {

    private final RelationshipService relationshipService;

    @PostMapping
    public ResponseEntity<ApiResponse<RelationshipResponse>> createRelationship(
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody RelationshipCreateRequest request, HttpServletRequest servletRequest) {
        RelationshipResponse response = relationshipService.createRelationship(principal.getId(), request);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.success("Relationship created successfully", response, servletRequest.getRequestURI()));
    }

    @GetMapping("/current")
    public ResponseEntity<ApiResponse<RelationshipResponse>> getCurrentRelationship(
            @AuthenticationPrincipal UserPrincipal principal, HttpServletRequest servletRequest) {
        RelationshipResponse response = relationshipService.getCurrentRelationship(principal.getId());
        return ResponseEntity.ok(ApiResponse.success("Active relationship retrieved", response, servletRequest.getRequestURI()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<RelationshipResponse>> getRelationshipById(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID id, HttpServletRequest servletRequest) {
        RelationshipResponse response = relationshipService.getRelationship(principal.getId(), id);
        return ResponseEntity.ok(ApiResponse.success("Relationship retrieved successfully", response, servletRequest.getRequestURI()));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<RelationshipResponse>> updateRelationship(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID id,
            @RequestParam String name, HttpServletRequest servletRequest) {
        RelationshipResponse response = relationshipService.updateRelationship(principal.getId(), id, name);
        return ResponseEntity.ok(ApiResponse.success("Relationship updated successfully", response, servletRequest.getRequestURI()));
    }
}
