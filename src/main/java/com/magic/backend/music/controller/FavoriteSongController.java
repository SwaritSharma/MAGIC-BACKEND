package com.magic.backend.music.controller;

import com.magic.backend.auth.security.UserPrincipal;
import com.magic.backend.common.dto.ApiResponse;
import com.magic.backend.music.dto.FavoriteSongRequest;
import com.magic.backend.music.dto.FavoriteSongResponse;
import com.magic.backend.music.service.FavoriteSongService;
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
@RequestMapping("/api/v1/music/favorites")
@RequiredArgsConstructor
public class FavoriteSongController {

    private final FavoriteSongService favoriteSongService;

    @PostMapping
    public ResponseEntity<ApiResponse<FavoriteSongResponse>> addFavorite(
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody FavoriteSongRequest request,
            HttpServletRequest servletRequest) {
        FavoriteSongResponse response = favoriteSongService.addFavorite(principal.getId(), request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Song added to favorites", response, servletRequest.getRequestURI()));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<FavoriteSongResponse>>> getFavorites(
            @AuthenticationPrincipal UserPrincipal principal,
            @RequestParam UUID relationshipId,
            HttpServletRequest servletRequest) {
        List<FavoriteSongResponse> response = favoriteSongService.getFavorites(principal.getId(), relationshipId);
        return ResponseEntity.ok(ApiResponse.success("Favorite songs retrieved", response, servletRequest.getRequestURI()));
    }

    @DeleteMapping("/{favoriteId}")
    public ResponseEntity<ApiResponse<Void>> removeFavorite(
            @AuthenticationPrincipal UserPrincipal principal,
            @RequestParam UUID relationshipId,
            @PathVariable UUID favoriteId,
            HttpServletRequest servletRequest) {
        favoriteSongService.removeFavorite(principal.getId(), relationshipId, favoriteId);
        return ResponseEntity.ok(ApiResponse.success("Song removed from favorites", null, servletRequest.getRequestURI()));
    }
}
