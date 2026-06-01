package com.magic.backend.music.repository;

import com.magic.backend.music.entity.Song;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface SongRepository extends JpaRepository<Song, UUID> {

    /** Look up cached song by Spotify track ID */
    Optional<Song> findBySpotifyId(String spotifyId);

    boolean existsBySpotifyId(String spotifyId);
}
