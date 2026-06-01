package com.magic.backend.memory.controller;

import com.magic.backend.auth.security.UserPrincipal;
import com.magic.backend.common.dto.ApiResponse;
import com.magic.backend.memory.dto.MemoryCreateRequest;
import com.magic.backend.memory.dto.MemoryResponse;
import com.magic.backend.memory.dto.MemoryUpdateRequest;
import com.magic.backend.memory.service.MemoryService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/memories")
@RequiredArgsConstructor
public class MemoryController {

    private final MemoryService memoryService;

    @PostMapping
    public ResponseEntity<ApiResponse<MemoryResponse>> createMemory(
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody MemoryCreateRequest request,
            HttpServletRequest servletRequest) {
        MemoryResponse response = memoryService.createMemory(principal.getId(), request);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.success("Memory created successfully", response, servletRequest.getRequestURI()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<MemoryResponse>> getMemoryById(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID id,
            HttpServletRequest servletRequest) {
        MemoryResponse response = memoryService.getMemoryById(principal.getId(), id);
        return ResponseEntity.ok(ApiResponse.success("Memory retrieved successfully", response, servletRequest.getRequestURI()));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<MemoryResponse>> updateMemory(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID id,
            @Valid @RequestBody MemoryUpdateRequest request,
            HttpServletRequest servletRequest) {
        MemoryResponse response = memoryService.updateMemory(principal.getId(), id, request);
        return ResponseEntity.ok(ApiResponse.success("Memory updated successfully", response, servletRequest.getRequestURI()));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteMemory(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID id,
            HttpServletRequest servletRequest) {
        memoryService.deleteMemory(principal.getId(), id);
        return ResponseEntity.ok(ApiResponse.success("Memory deleted successfully", null, servletRequest.getRequestURI()));
    }

    @PutMapping("/{id}/favorite")
    public ResponseEntity<ApiResponse<MemoryResponse>> toggleFavorite(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID id,
            HttpServletRequest servletRequest) {
        MemoryResponse response = memoryService.toggleFavorite(principal.getId(), id);
        return ResponseEntity.ok(ApiResponse.success("Memory favorite toggled successfully", response, servletRequest.getRequestURI()));
    }

    @GetMapping("/search")
    public ResponseEntity<ApiResponse<Page<MemoryResponse>>> searchMemories(
            @AuthenticationPrincipal UserPrincipal principal,
            @RequestParam(required = false) UUID relationshipId,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Boolean isFavorite,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(required = false) String tag,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            HttpServletRequest servletRequest) {

        Pageable pageable = PageRequest.of(page, size, Sort.by("memoryDate").descending().and(Sort.by("createdAt").descending()));
        Page<MemoryResponse> response = memoryService.searchMemories(
                principal.getId(),
                relationshipId,
                keyword,
                isFavorite,
                startDate,
                endDate,
                tag,
                pageable
        );
        return ResponseEntity.ok(ApiResponse.success("Memories search results retrieved successfully", response, servletRequest.getRequestURI()));
    }
}
