package com.magic.backend.chat.controller;

import com.magic.backend.auth.security.UserPrincipal;
import com.magic.backend.chat.dto.MessageSendRequest;
import com.magic.backend.chat.dto.MessageResponse;
import com.magic.backend.chat.service.MessageService;
import com.magic.backend.common.dto.ApiResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class MessageController {

    private final MessageService messageService;

    @PostMapping("/conversations/{conversationId}/messages")
    public ResponseEntity<ApiResponse<MessageResponse>> sendMessage(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID conversationId,
            @Valid @RequestBody MessageSendRequest request, HttpServletRequest servletRequest) {
        MessageResponse response = messageService.sendMessage(principal.getId(), conversationId, request);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.success("Message sent successfully", response, servletRequest.getRequestURI()));
    }

    @GetMapping("/conversations/{conversationId}/messages")
    public ResponseEntity<ApiResponse<Page<MessageResponse>>> getMessages(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID conversationId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            HttpServletRequest servletRequest) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        Page<MessageResponse> response = messageService.getMessages(principal.getId(), conversationId, pageable);
        return ResponseEntity.ok(ApiResponse.success("Messages retrieved successfully", response, servletRequest.getRequestURI()));
    }

    @PutMapping("/messages/{messageId}/read")
    public ResponseEntity<ApiResponse<Void>> markAsRead(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID messageId, HttpServletRequest servletRequest) {
        messageService.markAsRead(principal.getId(), messageId);
        return ResponseEntity.ok(ApiResponse.success("Message marked as read", null, servletRequest.getRequestURI()));
    }
}
