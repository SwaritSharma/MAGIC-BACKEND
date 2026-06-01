package com.magic.backend.music.repository;

import com.magic.backend.music.entity.PlaylistTrack;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface PlaylistTrackRepository extends JpaRepository<PlaylistTrack, UUID> {

    /** Returns all tracks for a playlist in display order */
    List<PlaylistTrack> findByPlaylistIdOrderByDisplayOrderAsc(UUID playlistId);

    Optional<PlaylistTrack> findByPlaylistIdAndSongId(UUID playlistId, UUID songId);

    boolean existsByPlaylistIdAndSongId(UUID playlistId, UUID songId);

    void deleteByPlaylistIdAndSongId(UUID playlistId, UUID songId);

    int countByPlaylistId(UUID playlistId);
}
