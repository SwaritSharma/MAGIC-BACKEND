package com.magic.backend.chat.controller;

import com.magic.backend.auth.security.UserPrincipal;
import com.magic.backend.chat.dto.ReactionRequest;
import com.magic.backend.chat.dto.ReactionResponse;
import com.magic.backend.chat.service.ReactionService;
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
@RequestMapping("/api/v1/messages/{messageId}/reactions")
@RequiredArgsConstructor
public class ReactionController {

    private final ReactionService reactionService;

    @PostMapping
    public ResponseEntity<ApiResponse<ReactionResponse>> addReaction(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID messageId,
            @Valid @RequestBody ReactionRequest request,
            HttpServletRequest servletRequest) {
        ReactionResponse response = reactionService.addReaction(principal.getId(), messageId, request);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.success("Reaction added successfully", response, servletRequest.getRequestURI()));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<ReactionResponse>>> getReactions(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID messageId,
            HttpServletRequest servletRequest) {
        List<ReactionResponse> response = reactionService.getReactions(principal.getId(), messageId);
        return ResponseEntity.ok(ApiResponse.success("Reactions retrieved successfully", response, servletRequest.getRequestURI()));
    }

    @DeleteMapping("/{reactionId}")
    public ResponseEntity<ApiResponse<Void>> removeReaction(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID messageId,
            @PathVariable UUID reactionId,
            HttpServletRequest servletRequest) {
        reactionService.removeReaction(principal.getId(), messageId, reactionId);
        return ResponseEntity.ok(ApiResponse.success("Reaction removed successfully", null, servletRequest.getRequestURI()));
    }
}
