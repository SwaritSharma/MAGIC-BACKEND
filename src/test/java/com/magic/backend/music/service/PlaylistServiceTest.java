package com.magic.backend.music.service;

import com.magic.backend.common.exception.BusinessException;
import com.magic.backend.common.exception.ResourceNotFoundException;
import com.magic.backend.music.dto.AddTrackRequest;
import com.magic.backend.music.dto.PlaylistRequest;
import com.magic.backend.music.dto.PlaylistResponse;
import com.magic.backend.music.dto.PlaylistTrackResponse;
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
class PlaylistServiceTest {

    @Mock private PlaylistRepository playlistRepository;
    @Mock private PlaylistTrackRepository playlistTrackRepository;
    @Mock private RelationshipService relationshipService;
    @Mock private RelationshipRepository relationshipRepository;
    @Mock private UserRepository userRepository;
    @Mock private SpotifyService spotifyService;
    @Mock private MusicMapper musicMapper;

    @InjectMocks
    private PlaylistService playlistService;

    private UUID userId;
    private UUID relationshipId;
    private UUID playlistId;
    private User user;
    private Relationship relationship;
    private Playlist playlist;

    @BeforeEach
    void setUp() {
        userId = UUID.randomUUID();
        relationshipId = UUID.randomUUID();
        playlistId = UUID.randomUUID();

        user = User.builder().email("test@example.com").build();
        user.setId(userId);

        relationship = Relationship.builder().name("Test Rel").build();
        relationship.setId(relationshipId);

        playlist = Playlist.builder()
                .relationship(relationship)
                .createdBy(user)
                .name("Road Trip")
                .isFavorite(false)
                .build();
        playlist.setId(playlistId);
    }

    @Test
    void createPlaylist_Success() {
        PlaylistRequest request = PlaylistRequest.builder()
                .name("Road Trip")
                .build();

        PlaylistResponse mockResp = PlaylistResponse.builder()
                .id(playlistId)
                .name("Road Trip")
                .build();

        doNothing().when(relationshipService).validateMembership(userId, relationshipId);
        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        when(relationshipRepository.findById(relationshipId)).thenReturn(Optional.of(relationship));
        when(playlistRepository.save(any())).thenReturn(playlist);
        when(musicMapper.toPlaylistResponse(any())).thenReturn(mockResp);

        PlaylistResponse result = playlistService.createPlaylist(userId, relationshipId, request);

        assertNotNull(result);
        assertEquals("Road Trip", result.getName());
        assertEquals(0, result.getTrackCount());
    }

    @Test
    void getPlaylists_Success() {
        PlaylistResponse mockResp = PlaylistResponse.builder().id(playlistId).build();

        doNothing().when(relationshipService).validateMembership(userId, relationshipId);
        when(playlistRepository.findByRelationshipIdOrderByCreatedAtDesc(relationshipId))
                .thenReturn(List.of(playlist));
        when(musicMapper.toPlaylistResponse(playlist)).thenReturn(mockResp);
        when(playlistTrackRepository.countByPlaylistId(playlistId)).thenReturn(5);

        List<PlaylistResponse> result = playlistService.getPlaylists(userId, relationshipId);

        assertEquals(1, result.size());
        assertEquals(5, result.get(0).getTrackCount());
    }

    @Test
    void addTrack_Success() {
        AddTrackRequest request = AddTrackRequest.builder().spotifyTrackId("123").build();
        Song song = Song.builder().title("Test Song").build();
        song.setId(UUID.randomUUID());
        
        PlaylistTrack track = PlaylistTrack.builder().playlist(playlist).song(song).addedBy(user).displayOrder(0).build();
        PlaylistTrackResponse mockResp = PlaylistTrackResponse.builder().build();

        when(playlistRepository.findById(playlistId)).thenReturn(Optional.of(playlist));
        doNothing().when(relationshipService).validateMembership(userId, relationshipId);
        when(spotifyService.getOrCacheSong("123")).thenReturn(song);
        when(playlistTrackRepository.existsByPlaylistIdAndSongId(playlistId, song.getId())).thenReturn(false);
        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        when(playlistTrackRepository.countByPlaylistId(playlistId)).thenReturn(0);
        when(playlistTrackRepository.save(any())).thenReturn(track);
        when(musicMapper.toPlaylistTrackResponse(track)).thenReturn(mockResp);

        PlaylistTrackResponse result = playlistService.addTrack(userId, playlistId, request);

        assertNotNull(result);
        verify(playlistTrackRepository).save(any());
    }

    @Test
    void addTrack_Duplicate_ThrowsException() {
        AddTrackRequest request = AddTrackRequest.builder().spotifyTrackId("123").build();
        Song song = Song.builder().build();
        song.setId(UUID.randomUUID());

        when(playlistRepository.findById(playlistId)).thenReturn(Optional.of(playlist));
        doNothing().when(relationshipService).validateMembership(userId, relationshipId);
        when(spotifyService.getOrCacheSong("123")).thenReturn(song);
        when(playlistTrackRepository.existsByPlaylistIdAndSongId(playlistId, song.getId())).thenReturn(true);

        assertThrows(BusinessException.class, () -> playlistService.addTrack(userId, playlistId, request));
    }
}
