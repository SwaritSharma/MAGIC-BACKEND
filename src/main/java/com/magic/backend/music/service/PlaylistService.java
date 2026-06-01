package com.magic.backend.music.service;

import com.magic.backend.common.exception.BusinessException;
import com.magic.backend.common.exception.ResourceNotFoundException;
import com.magic.backend.music.dto.*;
import com.magic.backend.music.entity.Playlist;
import com.magic.backend.music.entity.PlaylistTrack;
import com.magic.backend.music.entity.Song;
import com.magic.backend.music.mapper.MusicMapper;
import com.magic.backend.music.repository.PlaylistRepository;
import com.magic.backend.music.repository.PlaylistTrackRepository;
import com.magic.backend.relationship.entity.Relationship;
import com.magic.backend.relationship.repository.RelationshipRepository;
import com.magic.backend.relationship.service.RelationshipService;
import com.magic.backend.user.entity.User;
import com.magic.backend.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

/**
 * Playlist management service.
 * 
 * All operations enforce relationship membership using the existing
 * {@link RelationshipService#validateMembership} pattern — same as
 * MemoryService, TimelineEventService, etc.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class PlaylistService {

    private final PlaylistRepository playlistRepository;
    private final PlaylistTrackRepository playlistTrackRepository;
    private final RelationshipService relationshipService;
    private final RelationshipRepository relationshipRepository;
    private final UserRepository userRepository;
    private final SpotifyService spotifyService;
    private final MusicMapper musicMapper;

    @Transactional
    public PlaylistResponse createPlaylist(UUID currentUserId, UUID relationshipId, PlaylistRequest request) {
        relationshipService.validateMembership(currentUserId, relationshipId);

        User creator = userRepository.findById(currentUserId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        Relationship relationship = relationshipRepository.findById(relationshipId)
                .orElseThrow(() -> new ResourceNotFoundException("Relationship not found"));

        Playlist playlist = Playlist.builder()
                .relationship(relationship)
                .createdBy(creator)
                .name(request.getName())
                .description(request.getDescription())
                .coverEmoji(request.getCoverEmoji())
                .isFavorite(request.isFavorite())
                .build();

        Playlist saved = playlistRepository.save(playlist);
        log.info("Playlist '{}' created in relationship {} by user {}", saved.getName(), relationshipId, currentUserId);

        PlaylistResponse response = musicMapper.toPlaylistResponse(saved);
        response.setTrackCount(0);
        response.setTracks(List.of());
        return response;
    }

    @Transactional(readOnly = true)
    public List<PlaylistResponse> getPlaylists(UUID currentUserId, UUID relationshipId) {
        relationshipService.validateMembership(currentUserId, relationshipId);

        List<Playlist> playlists = playlistRepository.findByRelationshipIdOrderByCreatedAtDesc(relationshipId);
        return playlists.stream().map(p -> {
            PlaylistResponse resp = musicMapper.toPlaylistResponse(p);
            resp.setTrackCount(playlistTrackRepository.countByPlaylistId(p.getId()));
            resp.setTracks(null); // list view — no track details
            return resp;
        }).toList();
    }

    @Transactional(readOnly = true)
    public PlaylistResponse getPlaylist(UUID currentUserId, UUID playlistId) {
        Playlist playlist = playlistRepository.findById(playlistId)
                .orElseThrow(() -> new ResourceNotFoundException("Playlist not found"));

        relationshipService.validateMembership(currentUserId, playlist.getRelationship().getId());

        List<PlaylistTrack> tracks = playlistTrackRepository.findByPlaylistIdOrderByDisplayOrderAsc(playlistId);

        PlaylistResponse response = musicMapper.toPlaylistResponse(playlist);
        response.setTrackCount(tracks.size());
        response.setTracks(musicMapper.toPlaylistTrackResponseList(tracks));
        return response;
    }

    @Transactional
    public PlaylistResponse updatePlaylist(UUID currentUserId, UUID playlistId, PlaylistRequest request) {
        Playlist playlist = playlistRepository.findById(playlistId)
                .orElseThrow(() -> new ResourceNotFoundException("Playlist not found"));

        relationshipService.validateMembership(currentUserId, playlist.getRelationship().getId());

        playlist.setName(request.getName());
        playlist.setDescription(request.getDescription());
        playlist.setCoverEmoji(request.getCoverEmoji());
        playlist.setFavorite(request.isFavorite());

        Playlist saved = playlistRepository.save(playlist);
        log.info("Playlist '{}' updated by user {}", saved.getName(), currentUserId);

        int count = playlistTrackRepository.countByPlaylistId(playlistId);
        PlaylistResponse response = musicMapper.toPlaylistResponse(saved);
        response.setTrackCount(count);
        return response;
    }

    @Transactional
    public void deletePlaylist(UUID currentUserId, UUID playlistId) {
        Playlist playlist = playlistRepository.findById(playlistId)
                .orElseThrow(() -> new ResourceNotFoundException("Playlist not found"));

        relationshipService.validateMembership(currentUserId, playlist.getRelationship().getId());

        playlistRepository.delete(playlist);
        log.info("Playlist ID {} deleted by user {}", playlistId, currentUserId);
    }

    // ────────────────────────────────────────────────────────────────────
    // Track management
    // ────────────────────────────────────────────────────────────────────

    @Transactional
    public PlaylistTrackResponse addTrack(UUID currentUserId, UUID playlistId, AddTrackRequest request) {
        Playlist playlist = playlistRepository.findById(playlistId)
                .orElseThrow(() -> new ResourceNotFoundException("Playlist not found"));

        relationshipService.validateMembership(currentUserId, playlist.getRelationship().getId());

        // Resolve song from Spotify (or local cache)
        Song song = spotifyService.getOrCacheSong(request.getSpotifyTrackId());

        // Check for duplicate
        if (playlistTrackRepository.existsByPlaylistIdAndSongId(playlistId, song.getId())) {
            throw new BusinessException("This song is already in the playlist");
        }

        User adder = userRepository.findById(currentUserId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        int nextOrder = playlistTrackRepository.countByPlaylistId(playlistId);

        PlaylistTrack track = PlaylistTrack.builder()
                .playlist(playlist)
                .song(song)
                .addedBy(adder)
                .displayOrder(nextOrder)
                .build();

        PlaylistTrack saved = playlistTrackRepository.save(track);
        log.info("Track '{}' added to playlist '{}' by user {}", song.getTitle(), playlist.getName(), currentUserId);

        return musicMapper.toPlaylistTrackResponse(saved);
    }

    @Transactional
    public void removeTrack(UUID currentUserId, UUID playlistId, UUID trackId) {
        Playlist playlist = playlistRepository.findById(playlistId)
                .orElseThrow(() -> new ResourceNotFoundException("Playlist not found"));

        relationshipService.validateMembership(currentUserId, playlist.getRelationship().getId());

        PlaylistTrack track = playlistTrackRepository.findById(trackId)
                .orElseThrow(() -> new ResourceNotFoundException("Track not found in playlist"));

        if (!track.getPlaylist().getId().equals(playlistId)) {
            throw new BusinessException("Track does not belong to this playlist");
        }

        playlistTrackRepository.delete(track);
        log.info("Track ID {} removed from playlist '{}' by user {}", trackId, playlist.getName(), currentUserId);
    }
}
