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
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

/**
 * Favorite songs management — relationship-scoped.
 * 
 * Both partners in the relationship can add/view/remove favorites.
 * Duplicate prevention is enforced per (relationship_id, song_id).
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class FavoriteSongService {

    private final FavoriteSongRepository favoriteSongRepository;
    private final RelationshipService relationshipService;
    private final RelationshipRepository relationshipRepository;
    private final UserRepository userRepository;
    private final SpotifyService spotifyService;
    private final MusicMapper musicMapper;

    @Transactional
    public FavoriteSongResponse addFavorite(UUID currentUserId, FavoriteSongRequest request) {
        relationshipService.validateMembership(currentUserId, request.getRelationshipId());

        // Resolve or cache the song
        Song song = spotifyService.getOrCacheSong(request.getSpotifyTrackId());

        // Duplicate check
        if (favoriteSongRepository.existsByRelationshipIdAndSongId(request.getRelationshipId(), song.getId())) {
            throw new BusinessException("This song is already in your favorites");
        }

        User adder = userRepository.findById(currentUserId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        Relationship relationship = relationshipRepository.findById(request.getRelationshipId())
                .orElseThrow(() -> new ResourceNotFoundException("Relationship not found"));

        FavoriteSong favorite = FavoriteSong.builder()
                .relationship(relationship)
                .song(song)
                .addedBy(adder)
                .note(request.getNote())
                .build();

        FavoriteSong saved = favoriteSongRepository.save(favorite);
        log.info("Song '{}' added to favorites for relationship {} by user {}",
                song.getTitle(), request.getRelationshipId(), currentUserId);

        return musicMapper.toFavoriteSongResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<FavoriteSongResponse> getFavorites(UUID currentUserId, UUID relationshipId) {
        relationshipService.validateMembership(currentUserId, relationshipId);

        List<FavoriteSong> favorites = favoriteSongRepository.findByRelationshipIdOrderByCreatedAtDesc(relationshipId);
        return musicMapper.toFavoriteSongResponseList(favorites);
    }

    @Transactional
    public void removeFavorite(UUID currentUserId, UUID relationshipId, UUID favoriteId) {
        relationshipService.validateMembership(currentUserId, relationshipId);

        FavoriteSong favorite = favoriteSongRepository.findById(favoriteId)
                .orElseThrow(() -> new ResourceNotFoundException("Favorite song not found"));

        if (!favorite.getRelationship().getId().equals(relationshipId)) {
            throw new BusinessException("Favorite does not belong to this relationship");
        }

        favoriteSongRepository.delete(favorite);
        log.info("Favorite song ID {} removed from relationship {} by user {}",
                favoriteId, relationshipId, currentUserId);
    }
}
