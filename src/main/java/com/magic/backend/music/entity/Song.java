package com.magic.backend.music.entity;

import com.magic.backend.common.entity.AuditEntity;
import jakarta.persistence.*;
import lombok.*;

/**
 * Local cache of Spotify track metadata.
 * Songs are fetched from Spotify once and stored here to reduce API calls
 * and enable Tuffy AI to query them without re-calling Spotify.
 */
@Entity
@Table(name = "songs")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Song extends AuditEntity {

    @Column(name = "spotify_id", nullable = false, unique = true, length = 100)
    private String spotifyId;

    @Column(nullable = false, length = 255)
    private String title;

    @Column(name = "artist_name", nullable = false, length = 255)
    private String artistName;

    @Column(name = "artist_spotify_id", length = 100)
    private String artistSpotifyId;

    @Column(name = "album_name", length = 255)
    private String albumName;

    @Column(name = "album_spotify_id", length = 100)
    private String albumSpotifyId;

    @Column(name = "cover_art_url", length = 512)
    private String coverArtUrl;

    /** Spotify 30-second preview URL — may be null if not provided by Spotify */
    @Column(name = "preview_url", length = 512)
    private String previewUrl;

    @Column(name = "duration_ms")
    private Integer durationMs;

    @Column(name = "release_year")
    private Integer releaseYear;

    @Column(name = "popularity")
    private Integer popularity;

    @Column(name = "genres", length = 500)
    private String genres;
}
