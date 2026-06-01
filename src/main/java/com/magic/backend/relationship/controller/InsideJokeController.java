package com.magic.backend.relationship.controller;

import com.magic.backend.auth.security.UserPrincipal;
import com.magic.backend.common.dto.ApiResponse;
import com.magic.backend.relationship.dto.InsideJokeRequest;
import com.magic.backend.relationship.dto.InsideJokeResponse;
import com.magic.backend.relationship.service.InsideJokeService;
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
@RequestMapping("/api/v1/inside-jokes")
@RequiredArgsConstructor
public class InsideJokeController {

    private final InsideJokeService insideJokeService;

    @PostMapping
    public ResponseEntity<ApiResponse<InsideJokeResponse>> createJoke(
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody InsideJokeRequest request, HttpServletRequest servletRequest) {
        InsideJokeResponse response = insideJokeService.createJoke(principal.getId(), request);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.success("Inside joke created successfully", response, servletRequest.getRequestURI()));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<InsideJokeResponse>>> getJokes(
            @AuthenticationPrincipal UserPrincipal principal, HttpServletRequest servletRequest) {
        List<InsideJokeResponse> response = insideJokeService.getJokes(principal.getId());
        return ResponseEntity.ok(ApiResponse.success("Inside jokes retrieved successfully", response, servletRequest.getRequestURI()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<InsideJokeResponse>> getJokeById(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID id, HttpServletRequest servletRequest) {
        InsideJokeResponse response = insideJokeService.getJoke(principal.getId(), id);
        return ResponseEntity.ok(ApiResponse.success("Inside joke retrieved", response, servletRequest.getRequestURI()));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<InsideJokeResponse>> updateJoke(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID id,
            @Valid @RequestBody InsideJokeRequest request, HttpServletRequest servletRequest) {
        InsideJokeResponse response = insideJokeService.updateJoke(principal.getId(), id, request);
        return ResponseEntity.ok(ApiResponse.success("Inside joke updated", response, servletRequest.getRequestURI()));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteJoke(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID id, HttpServletRequest servletRequest) {
        insideJokeService.deleteJoke(principal.getId(), id);
        return ResponseEntity.ok(ApiResponse.success("Inside joke deleted", null, servletRequest.getRequestURI()));
    }
}
