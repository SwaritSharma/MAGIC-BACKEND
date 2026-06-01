package com.magic.backend.music.service;

import com.magic.backend.music.client.SpotifyApiClient;
import com.magic.backend.music.dto.*;
import com.magic.backend.music.entity.Song;
import com.magic.backend.music.mapper.MusicMapper;
import com.magic.backend.music.repository.SongRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Spotify integration service.
 * 
 * Proxies search queries to Spotify and manages the local song metadata cache.
 * When a track is explicitly fetched (getTrack), it is persisted locally so
 * future references (playlists, favorites, memory links) hit the database.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class SpotifyService {

    private final SpotifyApiClient spotifyApiClient;
    private final SongRepository songRepository;
    private final MusicMapper musicMapper;

    /**
     * Search Spotify for tracks, artists, or albums.
     * Results are not cached — this is a pass-through to the Spotify API.
     */
    public SpotifySearchResponse search(String query, String type, int limit) {
        return spotifyApiClient.search(query, type, limit);
    }

    /**
     * Get a Spotify track by its Spotify ID.
     * If the track is already in our local cache, returns from database.
     * Otherwise fetches from Spotify, persists locally, then returns.
     */
    @Transactional
    public SongResponse getTrack(String spotifyId) {
        // Check local cache first
        Song existing = songRepository.findBySpotifyId(spotifyId).orElse(null);
        if (existing != null) {
            log.debug("Song '{}' served from local cache", existing.getTitle());
            return musicMapper.toSongResponse(existing);
        }

        // Fetch from Spotify
        SpotifyTrackDto trackDto = spotifyApiClient.getTrack(spotifyId);
        if (trackDto == null) {
            throw new com.magic.backend.common.exception.ResourceNotFoundException(
                    "Spotify track not found: " + spotifyId);
        }

        // Persist to local cache
        Song song = musicMapper.toSongEntity(trackDto);
        Song saved = songRepository.save(song);
        log.info("Song '{}' by '{}' cached locally from Spotify", saved.getTitle(), saved.getArtistName());

        return musicMapper.toSongResponse(saved);
    }

    /**
     * Ensure a song exists in local cache. If not, fetch and cache it.
     * Returns the Song entity for FK linking.
     */
    @Transactional
    public Song getOrCacheSong(String spotifyId) {
        return songRepository.findBySpotifyId(spotifyId)
                .orElseGet(() -> {
                    SpotifyTrackDto trackDto = spotifyApiClient.getTrack(spotifyId);
                    if (trackDto == null) {
                        throw new com.magic.backend.common.exception.ResourceNotFoundException(
                                "Spotify track not found: " + spotifyId);
                    }
                    Song song = musicMapper.toSongEntity(trackDto);
                    Song saved = songRepository.save(song);
                    log.info("Song '{}' auto-cached from Spotify for linking", saved.getTitle());
                    return saved;
                });
    }

    /**
     * Get Spotify artist info (not cached locally — informational only).
     */
    public SpotifyArtistDto getArtist(String spotifyId) {
        SpotifyArtistDto artist = spotifyApiClient.getArtist(spotifyId);
        if (artist == null) {
            throw new com.magic.backend.common.exception.ResourceNotFoundException(
                    "Spotify artist not found: " + spotifyId);
        }
        return artist;
    }

    /**
     * Get Spotify album info (not cached locally — informational only).
     */
    public SpotifyAlbumDto getAlbum(String spotifyId) {
        SpotifyAlbumDto album = spotifyApiClient.getAlbum(spotifyId);
        if (album == null) {
            throw new com.magic.backend.common.exception.ResourceNotFoundException(
                    "Spotify album not found: " + spotifyId);
        }
        return album;
    }
}
