package com.magic.backend.memory.controller;

import com.magic.backend.auth.security.UserPrincipal;
import com.magic.backend.common.dto.ApiResponse;
import com.magic.backend.memory.dto.MemoryCommentRequest;
import com.magic.backend.memory.dto.MemoryCommentResponse;
import com.magic.backend.memory.service.MemoryCommentService;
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
@RequiredArgsConstructor
public class MemoryCommentController {

    private final MemoryCommentService memoryCommentService;

    @PostMapping("/api/v1/memories/{memoryId}/comments")
    public ResponseEntity<ApiResponse<MemoryCommentResponse>> addComment(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID memoryId,
            @Valid @RequestBody MemoryCommentRequest request,
            HttpServletRequest servletRequest) {
        MemoryCommentResponse response = memoryCommentService.addComment(principal.getId(), memoryId, request);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.success("Comment added successfully", response, servletRequest.getRequestURI()));
    }

    @GetMapping("/api/v1/memories/{memoryId}/comments")
    public ResponseEntity<ApiResponse<List<MemoryCommentResponse>>> getComments(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID memoryId,
            HttpServletRequest servletRequest) {
        List<MemoryCommentResponse> response = memoryCommentService.getCommentsByMemoryId(principal.getId(), memoryId);
        return ResponseEntity.ok(ApiResponse.success("Comments retrieved successfully", response, servletRequest.getRequestURI()));
    }

    @PutMapping("/api/v1/memories/comments/{commentId}")
    public ResponseEntity<ApiResponse<MemoryCommentResponse>> updateComment(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID commentId,
            @Valid @RequestBody MemoryCommentRequest request,
            HttpServletRequest servletRequest) {
        MemoryCommentResponse response = memoryCommentService.updateComment(principal.getId(), commentId, request);
        return ResponseEntity.ok(ApiResponse.success("Comment updated successfully", response, servletRequest.getRequestURI()));
    }

    @DeleteMapping({"/api/v1/memories/comments/{commentId}", "/api/v1/comments/{commentId}"})
    public ResponseEntity<ApiResponse<Void>> deleteComment(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID commentId,
            HttpServletRequest servletRequest) {
        memoryCommentService.deleteComment(principal.getId(), commentId);
        return ResponseEntity.ok(ApiResponse.success("Comment deleted successfully", null, servletRequest.getRequestURI()));
    }
}
