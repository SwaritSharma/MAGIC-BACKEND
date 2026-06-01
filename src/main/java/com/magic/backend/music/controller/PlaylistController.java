package com.magic.backend.music.controller;

import com.magic.backend.auth.security.UserPrincipal;
import com.magic.backend.common.dto.ApiResponse;
import com.magic.backend.music.dto.AddTrackRequest;
import com.magic.backend.music.dto.PlaylistRequest;
import com.magic.backend.music.dto.PlaylistResponse;
import com.magic.backend.music.dto.PlaylistTrackResponse;
import com.magic.backend.music.service.PlaylistService;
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
@RequestMapping("/api/v1/music/playlists")
@RequiredArgsConstructor
public class PlaylistController {

    private final PlaylistService playlistService;

    @PostMapping
    public ResponseEntity<ApiResponse<PlaylistResponse>> createPlaylist(
            @AuthenticationPrincipal UserPrincipal principal,
            @RequestParam UUID relationshipId,
            @Valid @RequestBody PlaylistRequest request,
            HttpServletRequest servletRequest) {
        PlaylistResponse response = playlistService.createPlaylist(principal.getId(), relationshipId, request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Playlist created successfully", response, servletRequest.getRequestURI()));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<PlaylistResponse>>> getPlaylists(
            @AuthenticationPrincipal UserPrincipal principal,
            @RequestParam UUID relationshipId,
            HttpServletRequest servletRequest) {
        List<PlaylistResponse> response = playlistService.getPlaylists(principal.getId(), relationshipId);
        return ResponseEntity.ok(ApiResponse.success("Playlists retrieved successfully", response, servletRequest.getRequestURI()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<PlaylistResponse>> getPlaylist(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID id,
            HttpServletRequest servletRequest) {
        PlaylistResponse response = playlistService.getPlaylist(principal.getId(), id);
        return ResponseEntity.ok(ApiResponse.success("Playlist retrieved successfully", response, servletRequest.getRequestURI()));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<PlaylistResponse>> updatePlaylist(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID id,
            @Valid @RequestBody PlaylistRequest request,
            HttpServletRequest servletRequest) {
        PlaylistResponse response = playlistService.updatePlaylist(principal.getId(), id, request);
        return ResponseEntity.ok(ApiResponse.success("Playlist updated successfully", response, servletRequest.getRequestURI()));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deletePlaylist(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID id,
            HttpServletRequest servletRequest) {
        playlistService.deletePlaylist(principal.getId(), id);
        return ResponseEntity.ok(ApiResponse.success("Playlist deleted successfully", null, servletRequest.getRequestURI()));
    }

    // ─── Track management ─────────────────────────────────────────────

    @PostMapping("/{id}/tracks")
    public ResponseEntity<ApiResponse<PlaylistTrackResponse>> addTrack(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID id,
            @Valid @RequestBody AddTrackRequest request,
            HttpServletRequest servletRequest) {
        PlaylistTrackResponse response = playlistService.addTrack(principal.getId(), id, request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Track added to playlist", response, servletRequest.getRequestURI()));
    }

    @DeleteMapping("/{id}/tracks/{trackId}")
    public ResponseEntity<ApiResponse<Void>> removeTrack(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID id,
            @PathVariable UUID trackId,
            HttpServletRequest servletRequest) {
        playlistService.removeTrack(principal.getId(), id, trackId);
        return ResponseEntity.ok(ApiResponse.success("Track removed from playlist", null, servletRequest.getRequestURI()));
    }
}
