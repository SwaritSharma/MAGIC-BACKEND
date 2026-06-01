package com.magic.backend.relationship.controller;

import com.magic.backend.auth.security.UserPrincipal;
import com.magic.backend.common.dto.ApiResponse;
import com.magic.backend.relationship.dto.TimelineEventRequest;
import com.magic.backend.relationship.dto.TimelineEventResponse;
import com.magic.backend.relationship.service.TimelineEventService;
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
@RequestMapping("/api/v1/timeline")
@RequiredArgsConstructor
public class TimelineController {

    private final TimelineEventService timelineEventService;

    @PostMapping
    public ResponseEntity<ApiResponse<TimelineEventResponse>> createEvent(
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody TimelineEventRequest request, HttpServletRequest servletRequest) {
        TimelineEventResponse response = timelineEventService.createEvent(principal.getId(), request);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.success("Timeline event created successfully", response, servletRequest.getRequestURI()));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<TimelineEventResponse>>> getEvents(
            @AuthenticationPrincipal UserPrincipal principal, HttpServletRequest servletRequest) {
        List<TimelineEventResponse> response = timelineEventService.getEvents(principal.getId());
        return ResponseEntity.ok(ApiResponse.success("Timeline events retrieved successfully", response, servletRequest.getRequestURI()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<TimelineEventResponse>> getEventById(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID id, HttpServletRequest servletRequest) {
        TimelineEventResponse response = timelineEventService.getEvent(principal.getId(), id);
        return ResponseEntity.ok(ApiResponse.success("Timeline event retrieved", response, servletRequest.getRequestURI()));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<TimelineEventResponse>> updateEvent(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID id,
            @Valid @RequestBody TimelineEventRequest request, HttpServletRequest servletRequest) {
        TimelineEventResponse response = timelineEventService.updateEvent(principal.getId(), id, request);
        return ResponseEntity.ok(ApiResponse.success("Timeline event updated", response, servletRequest.getRequestURI()));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteEvent(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID id, HttpServletRequest servletRequest) {
        timelineEventService.deleteEvent(principal.getId(), id);
        return ResponseEntity.ok(ApiResponse.success("Timeline event deleted", null, servletRequest.getRequestURI()));
    }
}
