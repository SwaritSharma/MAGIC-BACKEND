package com.magic.backend.music.repository;

import com.magic.backend.music.entity.FavoriteSong;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface FavoriteSongRepository extends JpaRepository<FavoriteSong, UUID> {

    @EntityGraph(attributePaths = {"song"})
    List<FavoriteSong> findByRelationshipIdOrderByCreatedAtDesc(UUID relationshipId);

    Optional<FavoriteSong> findByRelationshipIdAndSongId(UUID relationshipId, UUID songId);

    boolean existsByRelationshipIdAndSongId(UUID relationshipId, UUID songId);

    void deleteByRelationshipIdAndSongId(UUID relationshipId, UUID songId);
}
