package com.magic.backend.chat.controller;

import com.magic.backend.auth.security.UserPrincipal;
import com.magic.backend.chat.dto.ConversationCreateRequest;
import com.magic.backend.chat.dto.ConversationResponse;
import com.magic.backend.chat.service.ConversationService;
import com.magic.backend.common.dto.ApiResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/conversations")
@RequiredArgsConstructor
public class ConversationController {

    private final ConversationService conversationService;

    @PostMapping
    public ResponseEntity<ApiResponse<ConversationResponse>> createConversation(
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody ConversationCreateRequest request, HttpServletRequest servletRequest) {
        ConversationResponse response = conversationService.createConversation(principal.getId(), request);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.success("Conversation created successfully", response, servletRequest.getRequestURI()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<ConversationResponse>> getConversation(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID id, HttpServletRequest servletRequest) {
        ConversationResponse response = conversationService.getConversation(principal.getId(), id);
        return ResponseEntity.ok(ApiResponse.success("Conversation retrieved", response, servletRequest.getRequestURI()));
    }

    @GetMapping("/relationship/{relationshipId}")
    public ResponseEntity<ApiResponse<List<ConversationResponse>>> getConversationsForRelationship(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID relationshipId, HttpServletRequest servletRequest) {
        List<ConversationResponse> response = conversationService.getConversationsForRelationship(principal.getId(), relationshipId);
        return ResponseEntity.ok(ApiResponse.success("Conversations retrieved successfully", response, servletRequest.getRequestURI()));
    }
}
