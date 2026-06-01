package com.magic.backend.music.repository;

import com.magic.backend.music.entity.Playlist;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface PlaylistRepository extends JpaRepository<Playlist, UUID> {

    @EntityGraph(attributePaths = {"tracks", "tracks.song"})
    Optional<Playlist> findById(UUID id);

    @EntityGraph(attributePaths = {"tracks"})
    List<Playlist> findByRelationshipIdOrderByCreatedAtDesc(UUID relationshipId);

    List<Playlist> findByRelationshipIdAndIsFavoriteTrueOrderByCreatedAtDesc(UUID relationshipId);

    boolean existsByIdAndRelationshipId(UUID playlistId, UUID relationshipId);
}
