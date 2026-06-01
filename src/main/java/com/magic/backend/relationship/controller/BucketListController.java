package com.magic.backend.relationship.controller;

import com.magic.backend.auth.security.UserPrincipal;
import com.magic.backend.common.dto.ApiResponse;
import com.magic.backend.relationship.dto.BucketListItemRequest;
import com.magic.backend.relationship.dto.BucketListItemResponse;
import com.magic.backend.relationship.service.BucketListService;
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
@RequestMapping("/api/v1/bucket-list")
@RequiredArgsConstructor
public class BucketListController {

    private final BucketListService bucketListService;

    @PostMapping
    public ResponseEntity<ApiResponse<BucketListItemResponse>> createItem(
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody BucketListItemRequest request, HttpServletRequest servletRequest) {
        BucketListItemResponse response = bucketListService.createItem(principal.getId(), request);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.success("Bucket list item created successfully", response, servletRequest.getRequestURI()));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<BucketListItemResponse>>> getItems(
            @AuthenticationPrincipal UserPrincipal principal, HttpServletRequest servletRequest) {
        List<BucketListItemResponse> response = bucketListService.getItems(principal.getId());
        return ResponseEntity.ok(ApiResponse.success("Bucket list items retrieved successfully", response, servletRequest.getRequestURI()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<BucketListItemResponse>> getItemById(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID id, HttpServletRequest servletRequest) {
        BucketListItemResponse response = bucketListService.getItem(principal.getId(), id);
        return ResponseEntity.ok(ApiResponse.success("Bucket list item retrieved", response, servletRequest.getRequestURI()));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<BucketListItemResponse>> updateItem(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID id,
            @Valid @RequestBody BucketListItemRequest request, HttpServletRequest servletRequest) {
        BucketListItemResponse response = bucketListService.updateItem(principal.getId(), id, request);
        return ResponseEntity.ok(ApiResponse.success("Bucket list item updated", response, servletRequest.getRequestURI()));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteItem(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID id, HttpServletRequest servletRequest) {
        bucketListService.deleteItem(principal.getId(), id);
        return ResponseEntity.ok(ApiResponse.success("Bucket list item deleted", null, servletRequest.getRequestURI()));
    }
}
