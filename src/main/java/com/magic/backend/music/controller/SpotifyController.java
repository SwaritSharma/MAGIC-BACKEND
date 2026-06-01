package com.magic.backend.music.controller;

import com.magic.backend.auth.security.UserPrincipal;
import com.magic.backend.common.dto.ApiResponse;
import com.magic.backend.music.dto.*;
import com.magic.backend.music.service.SpotifyService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/music/spotify")
@RequiredArgsConstructor
public class SpotifyController {

    private final SpotifyService spotifyService;

    @GetMapping("/search")
    public ResponseEntity<ApiResponse<SpotifySearchResponse>> search(
            @AuthenticationPrincipal UserPrincipal principal,
            @RequestParam String q,
            @RequestParam(defaultValue = "track") String type,
            @RequestParam(defaultValue = "20") int limit,
            HttpServletRequest servletRequest) {
        SpotifySearchResponse response = spotifyService.search(q, type, limit);
        return ResponseEntity.ok(ApiResponse.success("Spotify search results retrieved", response, servletRequest.getRequestURI()));
    }

    @GetMapping("/tracks/{spotifyId}")
    public ResponseEntity<ApiResponse<SongResponse>> getTrack(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable String spotifyId,
            HttpServletRequest servletRequest) {
        SongResponse response = spotifyService.getTrack(spotifyId);
        return ResponseEntity.ok(ApiResponse.success("Track retrieved and cached", response, servletRequest.getRequestURI()));
    }

    @GetMapping("/artists/{spotifyId}")
    public ResponseEntity<ApiResponse<SpotifyArtistDto>> getArtist(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable String spotifyId,
            HttpServletRequest servletRequest) {
        SpotifyArtistDto response = spotifyService.getArtist(spotifyId);
        return ResponseEntity.ok(ApiResponse.success("Artist info retrieved", response, servletRequest.getRequestURI()));
    }

    @GetMapping("/albums/{spotifyId}")
    public ResponseEntity<ApiResponse<SpotifyAlbumDto>> getAlbum(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable String spotifyId,
            HttpServletRequest servletRequest) {
        SpotifyAlbumDto response = spotifyService.getAlbum(spotifyId);
        return ResponseEntity.ok(ApiResponse.success("Album info retrieved", response, servletRequest.getRequestURI()));
    }
}
