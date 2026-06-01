package com.magic.backend.music.dto;

import lombok.*;

/**
 * Normalized Spotify track data — returned from both Spotify proxy and local cache.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SpotifyTrackDto {
    private String spotifyId;
    private String title;
    private String artistName;
    private String artistSpotifyId;
    private String albumName;
    private String albumSpotifyId;
    private String coverArtUrl;
    private String previewUrl;
    private Integer durationMs;
    private Integer releaseYear;
}
