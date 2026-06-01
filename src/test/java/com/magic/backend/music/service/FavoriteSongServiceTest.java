package com.magic.backend.music.service;

import com.magic.backend.common.exception.BusinessException;
import com.magic.backend.common.exception.ResourceNotFoundException;
import com.magic.backend.music.dto.FavoriteSongRequest;
import com.magic.backend.music.dto.FavoriteSongResponse;
import com.magic.backend.music.entity.FavoriteSong;
import com.magic.backend.music.entity.Song;
import com.magic.backend.music.mapper.MusicMapper;
import com.magic.backend.music.repository.FavoriteSongRepository;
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
class FavoriteSongServiceTest {

    @Mock private FavoriteSongRepository favoriteSongRepository;
    @Mock private RelationshipService relationshipService;
    @Mock private RelationshipRepository relationshipRepository;
    @Mock private UserRepository userRepository;
    @Mock private SpotifyService spotifyService;
    @Mock private MusicMapper musicMapper;

    @InjectMocks
    private FavoriteSongService favoriteSongService;

    private UUID userId;
    private UUID relationshipId;
    private User user;
    private Relationship relationship;
    private Song song;

    @BeforeEach
    void setUp() {
        userId = UUID.randomUUID();
        relationshipId = UUID.randomUUID();

        user = User.builder().email("test@example.com").build();
        user.setId(userId);

        relationship = Relationship.builder().name("Test Rel").build();
        relationship.setId(relationshipId);

        song = Song.builder().title("Our Song").build();
        song.setId(UUID.randomUUID());
    }

    @Test
    void addFavorite_Success() {
        FavoriteSongRequest request = FavoriteSongRequest.builder()
                .relationshipId(relationshipId)
                .spotifyTrackId("123")
                .note("Love this")
                .build();

        FavoriteSong favorite = FavoriteSong.builder().relationship(relationship).song(song).addedBy(user).build();
        FavoriteSongResponse mockResp = FavoriteSongResponse.builder().id(UUID.randomUUID()).build();

        doNothing().when(relationshipService).validateMembership(userId, relationshipId);
        when(spotifyService.getOrCacheSong("123")).thenReturn(song);
        when(favoriteSongRepository.existsByRelationshipIdAndSongId(relationshipId, song.getId())).thenReturn(false);
        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        when(relationshipRepository.findById(relationshipId)).thenReturn(Optional.of(relationship));
        when(favoriteSongRepository.save(any())).thenReturn(favorite);
        when(musicMapper.toFavoriteSongResponse(favorite)).thenReturn(mockResp);

        FavoriteSongResponse result = favoriteSongService.addFavorite(userId, request);

        assertNotNull(result);
        verify(favoriteSongRepository).save(any());
    }

    @Test
    void addFavorite_Duplicate_ThrowsException() {
        FavoriteSongRequest request = FavoriteSongRequest.builder()
                .relationshipId(relationshipId)
                .spotifyTrackId("123")
                .build();

        doNothing().when(relationshipService).validateMembership(userId, relationshipId);
        when(spotifyService.getOrCacheSong("123")).thenReturn(song);
        when(favoriteSongRepository.existsByRelationshipIdAndSongId(relationshipId, song.getId())).thenReturn(true);

        assertThrows(BusinessException.class, () -> favoriteSongService.addFavorite(userId, request));
    }

    @Test
    void getFavorites_Success() {
        FavoriteSong favorite = FavoriteSong.builder().build();
        FavoriteSongResponse mockResp = FavoriteSongResponse.builder().build();

        doNothing().when(relationshipService).validateMembership(userId, relationshipId);
        when(favoriteSongRepository.findByRelationshipIdOrderByCreatedAtDesc(relationshipId))
                .thenReturn(List.of(favorite));
        when(musicMapper.toFavoriteSongResponseList(any())).thenReturn(List.of(mockResp));

        List<FavoriteSongResponse> result = favoriteSongService.getFavorites(userId, relationshipId);

        assertEquals(1, result.size());
    }

    @Test
    void removeFavorite_Success() {
        UUID favId = UUID.randomUUID();
        FavoriteSong favorite = FavoriteSong.builder().relationship(relationship).build();

        doNothing().when(relationshipService).validateMembership(userId, relationshipId);
        when(favoriteSongRepository.findById(favId)).thenReturn(Optional.of(favorite));

        favoriteSongService.removeFavorite(userId, relationshipId, favId);

        verify(favoriteSongRepository).delete(favorite);
    }
}
