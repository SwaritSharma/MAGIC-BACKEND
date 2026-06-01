package com.magic.backend.music.service;

import com.magic.backend.common.exception.ResourceNotFoundException;
import com.magic.backend.music.client.SpotifyApiClient;
import com.magic.backend.music.dto.*;
import com.magic.backend.music.entity.Song;
import com.magic.backend.music.mapper.MusicMapper;
import com.magic.backend.music.repository.SongRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SpotifyServiceTest {

    @Mock private SpotifyApiClient spotifyApiClient;
    @Mock private SongRepository songRepository;
    @Mock private MusicMapper musicMapper;

    @InjectMocks
    private SpotifyService spotifyService;

    private UUID songId;
    private Song song;
    private SpotifyTrackDto trackDto;
    private SongResponse songResponse;

    @BeforeEach
    void setUp() {
        songId = UUID.randomUUID();

        song = Song.builder()
                .spotifyId("4uLU6hMCjMI75M1A2tKUQC")
                .title("Never Gonna Give You Up")
                .artistName("Rick Astley")
                .artistSpotifyId("0gxyHStUsqpMadRV0Di1Qt")
                .albumName("Whenever You Need Somebody")
                .durationMs(213000)
                .releaseYear(1987)
                .build();
        song.setId(songId);

        trackDto = SpotifyTrackDto.builder()
                .spotifyId("4uLU6hMCjMI75M1A2tKUQC")
                .title("Never Gonna Give You Up")
                .artistName("Rick Astley")
                .artistSpotifyId("0gxyHStUsqpMadRV0Di1Qt")
                .albumName("Whenever You Need Somebody")
                .durationMs(213000)
                .releaseYear(1987)
                .build();

        songResponse = SongResponse.builder()
                .id(songId)
                .spotifyId("4uLU6hMCjMI75M1A2tKUQC")
                .title("Never Gonna Give You Up")
                .artistName("Rick Astley")
                .build();
    }

    @Test
    void search_Success() {
        SpotifySearchResponse mockResp = SpotifySearchResponse.builder()
                .tracks(List.of(trackDto))
                .artists(List.of())
                .albums(List.of())
                .build();

        when(spotifyApiClient.search("Rick Astley", "track", 20)).thenReturn(mockResp);

        SpotifySearchResponse result = spotifyService.search("Rick Astley", "track", 20);

        assertNotNull(result);
        assertEquals(1, result.getTracks().size());
        assertEquals("Never Gonna Give You Up", result.getTracks().get(0).getTitle());
    }

    @Test
    void getTrack_CacheHit_ReturnsFromDatabase() {
        when(songRepository.findBySpotifyId("4uLU6hMCjMI75M1A2tKUQC")).thenReturn(Optional.of(song));
        when(musicMapper.toSongResponse(song)).thenReturn(songResponse);

        SongResponse result = spotifyService.getTrack("4uLU6hMCjMI75M1A2tKUQC");

        assertNotNull(result);
        assertEquals("Never Gonna Give You Up", result.getTitle());
        verify(spotifyApiClient, never()).getTrack(any());
    }

    @Test
    void getTrack_CacheMiss_FetchesAndCaches() {
        when(songRepository.findBySpotifyId("4uLU6hMCjMI75M1A2tKUQC")).thenReturn(Optional.empty());
        when(spotifyApiClient.getTrack("4uLU6hMCjMI75M1A2tKUQC")).thenReturn(trackDto);
        when(musicMapper.toSongEntity(trackDto)).thenReturn(song);
        when(songRepository.save(song)).thenReturn(song);
        when(musicMapper.toSongResponse(song)).thenReturn(songResponse);

        SongResponse result = spotifyService.getTrack("4uLU6hMCjMI75M1A2tKUQC");

        assertNotNull(result);
        verify(songRepository).save(any(Song.class));
    }

    @Test
    void getTrack_NotFound_ThrowsException() {
        when(songRepository.findBySpotifyId("nonexistent")).thenReturn(Optional.empty());
        when(spotifyApiClient.getTrack("nonexistent")).thenReturn(null);

        assertThrows(ResourceNotFoundException.class, () -> spotifyService.getTrack("nonexistent"));
    }

    @Test
    void getOrCacheSong_ExistingInCache_ReturnsEntity() {
        when(songRepository.findBySpotifyId("4uLU6hMCjMI75M1A2tKUQC")).thenReturn(Optional.of(song));

        Song result = spotifyService.getOrCacheSong("4uLU6hMCjMI75M1A2tKUQC");

        assertNotNull(result);
        assertEquals("Never Gonna Give You Up", result.getTitle());
        verify(spotifyApiClient, never()).getTrack(any());
    }

    @Test
    void getArtist_NotFound_ThrowsException() {
        when(spotifyApiClient.getArtist("nonexistent")).thenReturn(null);

        assertThrows(ResourceNotFoundException.class, () -> spotifyService.getArtist("nonexistent"));
    }

    @Test
    void getAlbum_NotFound_ThrowsException() {
        when(spotifyApiClient.getAlbum("nonexistent")).thenReturn(null);

        assertThrows(ResourceNotFoundException.class, () -> spotifyService.getAlbum("nonexistent"));
    }
}
